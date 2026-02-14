package com.example.clinicreminders.models

import com.squareup.moshi.Json

data class RegisterRequest(
    val email: String,
    val password: String,
)

data class LoginRequest(
    val email: String,
    val password: String,
)

data class TokenResponse(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String,
)

data class Patient(
    val id: Int,
    val name: String,
    @Json(name = "phone_e164") val phoneE164: String,
    @Json(name = "created_at") val createdAt: String,
)

data class CreatePatientRequest(
    val name: String,
    @Json(name = "phone_e164") val phoneE164: String,
)

data class UpdatePatientRequest(
    val name: String? = null,
    @Json(name = "phone_e164") val phoneE164: String? = null,
)

enum class ReminderType {
    FOLLOWUP,
    MEDS,
    LAB,
    VACCINE,
    POSTOP,
}

enum class ReminderChannel {
    WHATSAPP,
    SMS,
}

enum class ReminderStatus {
    PENDING,
    SENT,
    FAILED,
}

data class Reminder(
    val id: Int,
    @Json(name = "patient_id") val patientId: Int,
    val type: ReminderType,
    @Json(name = "scheduled_at") val scheduledAt: String,
    val message: String,
    val channel: ReminderChannel,
    val status: ReminderStatus,
    @Json(name = "last_error") val lastError: String?,
)

data class CreateReminderRequest(
    @Json(name = "patient_id") val patientId: Int,
    val type: ReminderType,
    @Json(name = "scheduled_at") val scheduledAt: String,
    val message: String,
    val channel: ReminderChannel,
)

data class UpdateReminderRequest(
    @Json(name = "patient_id") val patientId: Int? = null,
    val type: ReminderType? = null,
    @Json(name = "scheduled_at") val scheduledAt: String? = null,
    val message: String? = null,
    val channel: ReminderChannel? = null,
    val status: ReminderStatus? = null,
    @Json(name = "last_error") val lastError: String? = null,
)

data class SummaryResponse(
    @Json(name = "from") val from: String,
    val to: String,
    val total: Int,
    @Json(name = "by_status") val byStatus: Map<String, Int>,
    @Json(name = "by_type") val byType: Map<String, Int>,
)
