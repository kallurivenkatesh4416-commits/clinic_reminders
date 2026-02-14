from __future__ import annotations

from dataclasses import dataclass

import httpx

from app.core.config import settings


class ProviderConfigError(RuntimeError):
    pass


class ProviderSendError(RuntimeError):
    pass


class NotificationProvider:
    async def send(self, phone_e164: str, message: str) -> str:
        raise NotImplementedError


@dataclass
class WhatsAppProvider(NotificationProvider):
    api_version: str
    phone_number_id: str
    access_token: str

    @classmethod
    def from_settings(cls) -> "WhatsAppProvider":
        return cls(
            api_version=settings.whatsapp_api_version,
            phone_number_id=settings.whatsapp_phone_number_id,
            access_token=settings.whatsapp_access_token,
        )

    def _validate(self) -> None:
        missing = []
        if not self.phone_number_id:
            missing.append("WHATSAPP_PHONE_NUMBER_ID")
        if not self.access_token:
            missing.append("WHATSAPP_ACCESS_TOKEN")
        if missing:
            missing_text = ", ".join(missing)
            raise ProviderConfigError(f"WhatsApp provider missing env vars: {missing_text}")

    async def send(self, phone_e164: str, message: str) -> str:
        self._validate()
        url = f"https://graph.facebook.com/{self.api_version}/{self.phone_number_id}/messages"
        payload = {
            "messaging_product": "whatsapp",
            "to": phone_e164,
            "type": "text",
            "text": {"body": message},
        }
        headers = {
            "Authorization": f"Bearer {self.access_token}",
            "Content-Type": "application/json",
        }

        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.post(url, headers=headers, json=payload)

        if response.status_code >= 300:
            raise ProviderSendError(f"WhatsApp send failed: {response.status_code} {response.text}")

        data = response.json()
        messages = data.get("messages") or []
        if messages and isinstance(messages, list):
            message_id = messages[0].get("id")
            if message_id:
                return str(message_id)
        return "whatsapp_sent"


@dataclass
class SmsProvider(NotificationProvider):
    account_sid: str
    auth_token: str
    from_number: str

    @classmethod
    def from_settings(cls) -> "SmsProvider":
        return cls(
            account_sid=settings.twilio_account_sid,
            auth_token=settings.twilio_auth_token,
            from_number=settings.twilio_from_number,
        )

    def _validate(self) -> None:
        missing = []
        if not self.account_sid:
            missing.append("TWILIO_ACCOUNT_SID")
        if not self.auth_token:
            missing.append("TWILIO_AUTH_TOKEN")
        if not self.from_number:
            missing.append("TWILIO_FROM_NUMBER")
        if missing:
            missing_text = ", ".join(missing)
            raise ProviderConfigError(f"SMS provider missing env vars: {missing_text}")

    async def send(self, phone_e164: str, message: str) -> str:
        self._validate()
        url = f"https://api.twilio.com/2010-04-01/Accounts/{self.account_sid}/Messages.json"
        payload = {"To": phone_e164, "From": self.from_number, "Body": message}

        async with httpx.AsyncClient(timeout=20.0) as client:
            response = await client.post(url, data=payload, auth=(self.account_sid, self.auth_token))

        if response.status_code >= 300:
            raise ProviderSendError(f"Twilio send failed: {response.status_code} {response.text}")

        data = response.json()
        sid = data.get("sid")
        return str(sid) if sid else "sms_sent"
