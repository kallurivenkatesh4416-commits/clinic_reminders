package com.example.clinicreminders.data

import com.example.clinicreminders.models.CreatePatientRequest
import com.example.clinicreminders.models.Patient
import com.example.clinicreminders.models.UpdatePatientRequest
import com.example.clinicreminders.network.ApiService

class PatientRepository(private val api: ApiService) {
    suspend fun listPatients(): List<Patient> = api.listPatients()

    suspend fun createPatient(name: String, phoneE164: String): Patient {
        return api.createPatient(CreatePatientRequest(name = name, phoneE164 = phoneE164))
    }

    suspend fun getPatient(patientId: Int): Patient = api.getPatient(patientId)

    suspend fun updatePatient(patientId: Int, name: String?, phoneE164: String?): Patient {
        return api.updatePatient(patientId, UpdatePatientRequest(name = name, phoneE164 = phoneE164))
    }

    suspend fun deletePatient(patientId: Int) {
        api.deletePatient(patientId)
    }
}
