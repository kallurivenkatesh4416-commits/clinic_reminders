package com.example.clinicreminders

import android.content.Context
import com.example.clinicreminders.data.AuthRepository
import com.example.clinicreminders.data.PatientRepository
import com.example.clinicreminders.data.ReminderRepository
import com.example.clinicreminders.data.ReportsRepository
import com.example.clinicreminders.data.SessionManager
import com.example.clinicreminders.data.TokenStore
import com.example.clinicreminders.network.NetworkModule

class AppContainer(context: Context) {
    val sessionManager = SessionManager()
    private val tokenStore = TokenStore(context)
    private val api = NetworkModule.createApi(BuildConfig.BASE_URL, sessionManager)

    val authRepository = AuthRepository(api, tokenStore, sessionManager)
    val patientRepository = PatientRepository(api)
    val reminderRepository = ReminderRepository(api)
    val reportsRepository = ReportsRepository(api)

    suspend fun initialize() {
        sessionManager.setToken(tokenStore.getToken())
    }
}
