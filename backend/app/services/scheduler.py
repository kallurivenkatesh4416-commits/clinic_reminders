from __future__ import annotations

import asyncio
import logging
from datetime import datetime, timezone

from sqlalchemy import select
from sqlalchemy.orm import Session, joinedload

from app.core.config import settings
from app.db import SessionLocal
from app.models import Reminder, ReminderChannel, ReminderStatus
from app.services.providers import ProviderConfigError, SmsProvider, WhatsAppProvider

logger = logging.getLogger(__name__)


class ReminderScheduler:
    def __init__(self) -> None:
        self._task: asyncio.Task[None] | None = None
        self._stopped = False
        self._whatsapp = WhatsAppProvider.from_settings()
        self._sms = SmsProvider.from_settings()

    async def start(self) -> None:
        if self._task and not self._task.done():
            return
        self._stopped = False
        self._task = asyncio.create_task(self._loop(), name="reminder-scheduler")

    async def stop(self) -> None:
        self._stopped = True
        if self._task:
            self._task.cancel()
            try:
                await self._task
            except asyncio.CancelledError:
                pass
            finally:
                self._task = None

    async def _loop(self) -> None:
        while not self._stopped:
            try:
                await self.process_due_reminders()
            except Exception:  # noqa: BLE001
                logger.exception("Reminder scheduler iteration failed")
            await asyncio.sleep(settings.scheduler_poll_seconds)

    async def process_due_reminders(self) -> None:
        now = datetime.now(timezone.utc)
        db: Session = SessionLocal()
        try:
            due = db.execute(
                select(Reminder)
                .options(joinedload(Reminder.patient))
                .where(Reminder.status == ReminderStatus.PENDING, Reminder.scheduled_at <= now)
                .order_by(Reminder.scheduled_at.asc())
            ).scalars().all()

            for reminder in due:
                try:
                    await self._dispatch(reminder)
                    reminder.status = ReminderStatus.SENT
                    reminder.last_error = None
                except ProviderConfigError as exc:
                    reminder.status = ReminderStatus.FAILED
                    reminder.last_error = str(exc)
                except Exception as exc:  # noqa: BLE001
                    reminder.status = ReminderStatus.FAILED
                    reminder.last_error = f"Send failed: {exc}"

            if due:
                db.commit()
        finally:
            db.close()

    async def _dispatch(self, reminder: Reminder) -> None:
        if reminder.patient is None:
            raise RuntimeError("Reminder has no associated patient")
        if reminder.channel == ReminderChannel.WHATSAPP:
            await self._whatsapp.send(reminder.patient.phone_e164, reminder.message)
            return
        if reminder.channel == ReminderChannel.SMS:
            await self._sms.send(reminder.patient.phone_e164, reminder.message)
            return
        raise RuntimeError(f"Unsupported channel: {reminder.channel}")
