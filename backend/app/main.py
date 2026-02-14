from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.db import Base, engine
from app.routers import auth, patients, reminders, reports
from app.services.scheduler import ReminderScheduler

scheduler = ReminderScheduler()


@asynccontextmanager
async def lifespan(_: FastAPI):
    Base.metadata.create_all(bind=engine)
    await scheduler.start()
    try:
        yield
    finally:
        await scheduler.stop()


app = FastAPI(
    title="Clinic Follow-up & Reminders API",
    version="1.0.0",
    description="MVP backend for clinic patient follow-ups and reminder delivery.",
    lifespan=lifespan,
)

app.include_router(auth.router)
app.include_router(patients.router)
app.include_router(reminders.router)
app.include_router(reports.router)


@app.get("/health", tags=["health"])
def health_check() -> dict[str, str]:
    return {"status": "ok"}
