from datetime import datetime, timedelta, timezone

from app.core.security import hash_password
from app.db import Base, SessionLocal, engine
from app.models import Patient, Reminder, ReminderChannel, ReminderStatus, ReminderType, User


def run() -> None:
    Base.metadata.create_all(bind=engine)
    db = SessionLocal()
    try:
        if not db.query(User).filter(User.email == "admin@clinic.com").first():
            db.add(User(email="admin@clinic.com", password_hash=hash_password("Password123")))

        patient = db.query(Patient).filter(Patient.phone_e164 == "+15551234567").first()
        if not patient:
            patient = Patient(name="John Carter", phone_e164="+15551234567")
            db.add(patient)
            db.flush()

        has_reminders = db.query(Reminder).filter(Reminder.patient_id == patient.id).count() > 0
        if not has_reminders:
            db.add(
                Reminder(
                    patient_id=patient.id,
                    type=ReminderType.FOLLOWUP,
                    scheduled_at=datetime.now(timezone.utc) + timedelta(minutes=1),
                    message="How are you feeling after your visit? Reply if you need assistance.",
                    channel=ReminderChannel.SMS,
                    status=ReminderStatus.PENDING,
                )
            )

        db.commit()
        print("Sample data created/verified.")
        print("Login: admin@clinic.com / Password123")
    finally:
        db.close()


if __name__ == "__main__":
    run()
