package com.example.clinicreminders.data

import com.example.clinicreminders.models.RegisterRequest
import com.example.clinicreminders.network.ApiService

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore,
    private val sessionManager: SessionManager,
) {
    suspend fun register(email: String, password: String) {
        api.register(RegisterRequest(email = email, password = password))
    }

    suspend fun login(email: String, password: String) {
        val response = api.login(com.example.clinicreminders.models.LoginRequest(email, password))
        tokenStore.saveToken(response.accessToken)
        sessionManager.setToken(response.accessToken)
    }

    suspend fun logout() {
        tokenStore.clearToken()
        sessionManager.setToken(null)
    }
}
