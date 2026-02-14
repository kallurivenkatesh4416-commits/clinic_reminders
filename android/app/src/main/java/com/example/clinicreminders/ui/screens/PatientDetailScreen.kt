package com.example.clinicreminders.ui.screens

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
import com.example.clinicreminders.data.PatientRepository
import com.example.clinicreminders.data.ReminderRepository
import com.example.clinicreminders.models.Patient
import com.example.clinicreminders.models.Reminder
import com.example.clinicreminders.models.ReminderChannel
import com.example.clinicreminders.models.ReminderType
import com.example.clinicreminders.ui.components.ReminderStatusBadge
import com.example.clinicreminders.ui.components.SimpleDropdown
import java.time.Instant
import kotlinx.coroutines.launch

@Composable
fun PatientDetailScreen(
    patientId: Int,
    patientRepository: PatientRepository,
    reminderRepository: ReminderRepository,
    onBack: () -> Unit,
) {
    var patient by remember { mutableStateOf<Patient?>(null) }
    var reminders by remember { mutableStateOf<List<Reminder>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var selectedType by remember { mutableStateOf(ReminderType.FOLLOWUP) }
    var selectedChannel by remember { mutableStateOf(ReminderChannel.SMS) }
    var scheduledAt by remember { mutableStateOf(Instant.now().plusSeconds(3600).toString()) }
    var message by remember { mutableStateOf("Please follow up with the clinic.") }

    val scope = rememberCoroutineScope()

    fun loadData() {
        scope.launch {
            loading = true
            error = null
            try {
                patient = patientRepository.getPatient(patientId)
                reminders = reminderRepository.listReminders(patientId = patientId)
            } catch (e: Exception) {
                error = e.message ?: "Failed to load patient details"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(patientId) {
        loadData()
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
                text = patient?.name ?: "Patient #$patientId",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Button(onClick = onBack) { Text("Back") }
        }

        patient?.let {
            Text("Phone: ${it.phoneE164}")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Add Reminder", style = MaterialTheme.typography.titleMedium)
                SimpleDropdown(
                    label = "Type",
                    options = ReminderType.entries,
                    selected = selectedType,
                    toLabel = { it.name },
                    onSelected = { selectedType = it },
                )
                SimpleDropdown(
                    label = "Channel",
                    options = ReminderChannel.entries,
                    selected = selectedChannel,
                    toLabel = { it.name },
                    onSelected = { selectedChannel = it },
                )
                OutlinedTextField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it },
                    label = { Text("Scheduled At (ISO-8601 UTC)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                reminderRepository.createReminder(
                                    patientId = patientId,
                                    type = selectedType,
                                    scheduledAt = scheduledAt,
                                    message = message,
                                    channel = selectedChannel,
                                )
                                reminders = reminderRepository.listReminders(patientId = patientId)
                            } catch (e: Exception) {
                                error = e.message ?: "Could not add reminder"
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Create Reminder")
                }
            }
        }

        if (loading) {
            CircularProgressIndicator()
        }
        error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Text("Reminders", style = MaterialTheme.typography.titleMedium)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(reminders) { reminder ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${reminder.type} via ${reminder.channel}")
                            ReminderStatusBadge(status = reminder.status)
                        }
                        Text("When: ${reminder.scheduledAt}")
                        Text("Message: ${reminder.message}")
                        reminder.lastError?.takeIf { it.isNotBlank() }?.let { err ->
                            Text("Error: $err", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
