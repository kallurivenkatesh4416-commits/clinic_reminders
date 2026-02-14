package com.example.clinicreminders.data

import com.example.clinicreminders.models.SummaryResponse
import com.example.clinicreminders.network.ApiService

class ReportsRepository(private val api: ApiService) {
    suspend fun summary(from: String, to: String): SummaryResponse {
        return api.getSummary(from = from, to = to)
    }
}
