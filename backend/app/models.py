from __future__ import annotations

import enum
from datetime import datetime, timezone

from sqlalchemy import Column, DateTime, Enum, ForeignKey, Integer, String, Text
from sqlalchemy.orm import relationship

from app.db import Base


class ReminderType(str, enum.Enum):
    FOLLOWUP = "FOLLOWUP"
    MEDS = "MEDS"
    LAB = "LAB"
    VACCINE = "VACCINE"
    POSTOP = "POSTOP"


class ReminderChannel(str, enum.Enum):
    WHATSAPP = "WHATSAPP"
    SMS = "SMS"


class ReminderStatus(str, enum.Enum):
    PENDING = "PENDING"
    SENT = "SENT"
    FAILED = "FAILED"


class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String(255), unique=True, index=True, nullable=False)
    password_hash = Column(String(255), nullable=False)


class Patient(Base):
    __tablename__ = "patients"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(255), nullable=False)
    phone_e164 = Column(String(20), nullable=False)
    created_at = Column(DateTime(timezone=True), nullable=False, default=lambda: datetime.now(timezone.utc))

    reminders = relationship(
        "Reminder",
        back_populates="patient",
        cascade="all, delete-orphan",
        passive_deletes=True,
    )


class Reminder(Base):
    __tablename__ = "reminders"

    id = Column(Integer, primary_key=True, index=True)
    patient_id = Column(Integer, ForeignKey("patients.id", ondelete="CASCADE"), nullable=False, index=True)
    type = Column(Enum(ReminderType, name="reminder_type"), nullable=False)
    scheduled_at = Column(DateTime(timezone=True), nullable=False, index=True)
    message = Column(Text, nullable=False)
    channel = Column(Enum(ReminderChannel, name="reminder_channel"), nullable=False)
    status = Column(
        Enum(ReminderStatus, name="reminder_status"),
        nullable=False,
        default=ReminderStatus.PENDING,
        index=True,
    )
    last_error = Column(Text, nullable=True)

    patient = relationship("Patient", back_populates="reminders")
