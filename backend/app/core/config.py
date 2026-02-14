from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_env: str = "dev"
    database_url: str = "sqlite:///./clinic.db"
    jwt_secret_key: str = "replace-with-a-strong-secret"
    jwt_algorithm: str = "HS256"
    jwt_expire_minutes: int = 1440
    allow_dev_register: bool = True
    scheduler_poll_seconds: int = 60

    whatsapp_api_version: str = "v20.0"
    whatsapp_phone_number_id: str = ""
    whatsapp_access_token: str = ""

    twilio_account_sid: str = ""
    twilio_auth_token: str = ""
    twilio_from_number: str = ""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        case_sensitive=False,
        extra="ignore",
    )


settings = Settings()
