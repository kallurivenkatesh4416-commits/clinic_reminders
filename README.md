# Clinic Follow-up & Reminders MVP

Full-stack MVP with:
- `backend/`: FastAPI + SQLAlchemy + JWT + scheduler
- `android/`: Kotlin Android app using Jetpack Compose + Retrofit + DataStore

## Repo Layout

```text
clinic_reminders/
├─ backend/
│  ├─ app/
│  │  ├─ core/
│  │  ├─ routers/
│  │  └─ services/
│  ├─ .env.example
│  ├─ requirements.txt
│  └─ seed_sample.py
├─ android/
│  ├─ app/
│  ├─ build.gradle.kts
│  ├─ gradle.properties
│  └─ settings.gradle.kts
└─ README.md
```

## Backend (FastAPI)

### 1) Setup

From repo root:

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

Edit `backend/.env` as needed.

### 2) Run

```powershell
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Docs:
- Swagger UI: `http://localhost:8000/docs`
- Redoc: `http://localhost:8000/redoc`

### 3) Optional Sample Data

```powershell
python seed_sample.py
```

This creates:
- User: `admin@clinic.com`
- Password: `Password123`
- One sample patient and one pending reminder.

### 4) Env Variables

Required / configurable vars (see `backend/.env.example`):

- `APP_ENV` (`dev` by default)
- `DATABASE_URL` (default: `sqlite:///./clinic.db`)
- `JWT_SECRET_KEY`
- `JWT_ALGORITHM` (default: `HS256`)
- `JWT_EXPIRE_MINUTES` (default: `1440`)
- `ALLOW_DEV_REGISTER` (`true` for MVP)
- `SCHEDULER_POLL_SECONDS` (default: `60`)
- `WHATSAPP_API_VERSION` (default: `v20.0`)
- `WHATSAPP_PHONE_NUMBER_ID`
- `WHATSAPP_ACCESS_TOKEN`
- `TWILIO_ACCOUNT_SID`
- `TWILIO_AUTH_TOKEN`
- `TWILIO_FROM_NUMBER`

### Notes

- SQLite is default. For Postgres, set `DATABASE_URL` to your Postgres DSN, for example:
  - `postgresql+psycopg2://user:password@localhost:5432/clinic_reminders`
- Scheduler runs every minute and sends due `PENDING` reminders.
- If provider env vars are missing, reminders are marked `FAILED` with a clear error in `last_error`.

## Android App (Kotlin + Compose)

### 1) Open Project

- Open `android/` in Android Studio.

### 2) Configure Backend URL

Default base URL is in `android/gradle.properties`:

```properties
BASE_URL=http://10.0.2.2:8000/
```

Use:
- `http://10.0.2.2:8000/` for Android emulator
- `http://<your-lan-ip>:8000/` for physical device on same network

### 3) Run

- Let Gradle sync.
- Run app on emulator/device.

### Android Screens Included

- Login
- Patient list + add patient
- Patient detail with reminders list + add reminder
- Reports summary

## Quick API Flow (optional)

1. Register (dev only):

```bash
curl -X POST http://localhost:8000/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@clinic.com","password":"Password123"}'
```

2. Login:

```bash
curl -X POST http://localhost:8000/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@clinic.com","password":"Password123"}'
```

3. Use returned bearer token for `/patients`, `/reminders`, `/reports/summary`.
