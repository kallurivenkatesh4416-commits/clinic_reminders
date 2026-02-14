from datetime import datetime

from pydantic import BaseModel, ConfigDict, EmailStr, Field

from app.models import ReminderChannel, ReminderStatus, ReminderType


class UserRegister(BaseModel):
    email: EmailStr
    password: str = Field(min_length=6)


class LoginRequest(BaseModel):
    email: EmailStr
    password: str = Field(min_length=6)


class UserOut(BaseModel):
    id: int
    email: EmailStr

    model_config = ConfigDict(from_attributes=True)


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"


class PatientCreate(BaseModel):
    name: str = Field(min_length=1, max_length=255)
    phone_e164: str = Field(min_length=7, max_length=20, description="Phone number in E.164 format")


class PatientUpdate(BaseModel):
    name: str | None = Field(default=None, min_length=1, max_length=255)
    phone_e164: str | None = Field(default=None, min_length=7, max_length=20)


class PatientOut(BaseModel):
    id: int
    name: str
    phone_e164: str
    created_at: datetime

    model_config = ConfigDict(from_attributes=True)


class ReminderCreate(BaseModel):
    patient_id: int
    type: ReminderType
    scheduled_at: datetime
    message: str = Field(min_length=1)
    channel: ReminderChannel


class ReminderUpdate(BaseModel):
    patient_id: int | None = None
    type: ReminderType | None = None
    scheduled_at: datetime | None = None
    message: str | None = Field(default=None, min_length=1)
    channel: ReminderChannel | None = None
    status: ReminderStatus | None = None
    last_error: str | None = None


class ReminderOut(BaseModel):
    id: int
    patient_id: int
    type: ReminderType
    scheduled_at: datetime
    message: str
    channel: ReminderChannel
    status: ReminderStatus
    last_error: str | None = None

    model_config = ConfigDict(from_attributes=True)


class SummaryResponse(BaseModel):
    from_: datetime = Field(alias="from")
    to: datetime
    total: int
    by_status: dict[str, int]
    by_type: dict[str, int]

    model_config = ConfigDict(populate_by_name=True)
