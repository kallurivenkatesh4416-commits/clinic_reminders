package com.example.clinicreminders.network

import com.example.clinicreminders.models.CreatePatientRequest
import com.example.clinicreminders.models.CreateReminderRequest
import com.example.clinicreminders.models.LoginRequest
import com.example.clinicreminders.models.Patient
import com.example.clinicreminders.models.RegisterRequest
import com.example.clinicreminders.models.Reminder
import com.example.clinicreminders.models.SummaryResponse
import com.example.clinicreminders.models.TokenResponse
import com.example.clinicreminders.models.UpdatePatientRequest
import com.example.clinicreminders.models.UpdateReminderRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest)

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @GET("patients")
    suspend fun listPatients(): List<Patient>

    @POST("patients")
    suspend fun createPatient(@Body request: CreatePatientRequest): Patient

    @GET("patients/{id}")
    suspend fun getPatient(@Path("id") patientId: Int): Patient

    @PUT("patients/{id}")
    suspend fun updatePatient(@Path("id") patientId: Int, @Body request: UpdatePatientRequest): Patient

    @DELETE("patients/{id}")
    suspend fun deletePatient(@Path("id") patientId: Int)

    @GET("reminders")
    suspend fun listReminders(
        @Query("patient_id") patientId: Int? = null,
        @Query("status") status: String? = null,
    ): List<Reminder>

    @POST("reminders")
    suspend fun createReminder(@Body request: CreateReminderRequest): Reminder

    @GET("reminders/{id}")
    suspend fun getReminder(@Path("id") reminderId: Int): Reminder

    @PUT("reminders/{id}")
    suspend fun updateReminder(@Path("id") reminderId: Int, @Body request: UpdateReminderRequest): Reminder

    @DELETE("reminders/{id}")
    suspend fun deleteReminder(@Path("id") reminderId: Int)

    @GET("reports/summary")
    suspend fun getSummary(
        @Query("from") from: String,
        @Query("to") to: String,
    ): SummaryResponse
}
