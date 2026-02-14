package com.example.clinicreminders.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clinicreminders.data.AuthRepository
import com.example.clinicreminders.data.PatientRepository
import com.example.clinicreminders.models.Patient
import kotlinx.coroutines.launch

@Composable
fun PatientsScreen(
    patientRepository: PatientRepository,
    authRepository: AuthRepository,
    onOpenPatient: (Int) -> Unit,
    onOpenReports: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    var patients by remember { mutableStateOf<List<Patient>>(emptyList()) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun loadPatients() {
        scope.launch {
            loading = true
            error = null
            try {
                patients = patientRepository.listPatients()
            } catch (e: Exception) {
                error = e.message ?: "Could not load patients"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadPatients()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Patients",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenReports) { Text("Reports") }
                Button(onClick = {
                    scope.launch {
                        authRepository.logout()
                        onLoggedOut()
                    }
                }) {
                    Text("Logout")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Add Patient", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone (+E.164)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        scope.launch {
                            if (name.isBlank() || phone.isBlank()) return@launch
                            loading = true
                            error = null
                            try {
                                patientRepository.createPatient(name.trim(), phone.trim())
                                name = ""
                                phone = ""
                                patients = patientRepository.listPatients()
                            } catch (e: Exception) {
                                error = e.message ?: "Could not add patient"
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Patient")
                }
            }
        }

        if (loading) {
            CircularProgressIndicator()
        }
        error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(patients) { patient ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPatient(patient.id) },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(patient.name, style = MaterialTheme.typography.titleMedium)
                        Text(patient.phoneE164, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
