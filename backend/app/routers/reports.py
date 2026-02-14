from datetime import datetime

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy import func
from sqlalchemy.orm import Session

from app.deps import get_current_user, get_db
from app.models import Reminder, User
from app.schemas import SummaryResponse

router = APIRouter(prefix="/reports", tags=["reports"])


@router.get("/summary", response_model=SummaryResponse)
def get_summary(
    from_: datetime = Query(alias="from"),
    to: datetime = Query(),
    db: Session = Depends(get_db),
    _: User = Depends(get_current_user),
) -> SummaryResponse:
    if from_ > to:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="'from' must be earlier than or equal to 'to'",
        )

    base = db.query(Reminder).filter(Reminder.scheduled_at >= from_, Reminder.scheduled_at <= to)
    total = base.count()

    by_status_rows = (
        db.query(Reminder.status, func.count(Reminder.id))
        .filter(Reminder.scheduled_at >= from_, Reminder.scheduled_at <= to)
        .group_by(Reminder.status)
        .all()
    )
    by_type_rows = (
        db.query(Reminder.type, func.count(Reminder.id))
        .filter(Reminder.scheduled_at >= from_, Reminder.scheduled_at <= to)
        .group_by(Reminder.type)
        .all()
    )

    by_status = {str(status_value.value): count for status_value, count in by_status_rows}
    by_type = {str(type_value.value): count for type_value, count in by_type_rows}

    return SummaryResponse(
        **{
            "from": from_,
            "to": to,
            "total": total,
            "by_status": by_status,
            "by_type": by_type,
        }
    )
