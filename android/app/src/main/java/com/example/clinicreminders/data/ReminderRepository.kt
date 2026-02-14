package com.example.clinicreminders.data

import com.example.clinicreminders.models.CreateReminderRequest
import com.example.clinicreminders.models.Reminder
import com.example.clinicreminders.models.ReminderChannel
import com.example.clinicreminders.models.ReminderStatus
import com.example.clinicreminders.models.ReminderType
import com.example.clinicreminders.models.UpdateReminderRequest
import com.example.clinicreminders.network.ApiService

class ReminderRepository(private val api: ApiService) {
    suspend fun listReminders(patientId: Int? = null, status: ReminderStatus? = null): List<Reminder> {
        return api.listReminders(patientId = patientId, status = status?.name)
    }

    suspend fun createReminder(
        patientId: Int,
        type: ReminderType,
        scheduledAt: String,
        message: String,
        channel: ReminderChannel,
    ): Reminder {
        return api.createReminder(
            CreateReminderRequest(
                patientId = patientId,
                type = type,
                scheduledAt = scheduledAt,
                message = message,
                channel = channel,
            )
        )
    }

    suspend fun updateReminder(reminderId: Int, status: ReminderStatus): Reminder {
        return api.updateReminder(reminderId, UpdateReminderRequest(status = status))
    }

    suspend fun deleteReminder(reminderId: Int) {
        api.deleteReminder(reminderId)
    }
}
