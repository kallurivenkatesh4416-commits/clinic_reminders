package com.example.clinicreminders.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clinicreminders.data.ReportsRepository
import com.example.clinicreminders.models.SummaryResponse
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

@Composable
fun ReportsScreen(
    reportsRepository: ReportsRepository,
    onBack: () -> Unit,
) {
    var from by remember { mutableStateOf(Instant.now().minus(7, ChronoUnit.DAYS).toString()) }
    var to by remember { mutableStateOf(Instant.now().plus(1, ChronoUnit.DAYS).toString()) }
    var summary by remember { mutableStateOf<SummaryResponse?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Reports Summary",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Button(onClick = onBack) { Text("Back") }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = from,
                    onValueChange = { from = it },
                    label = { Text("From (ISO-8601 UTC)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = to,
                    onValueChange = { to = it },
                    label = { Text("To (ISO-8601 UTC)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        scope.launch {
                            loading = true
                            error = null
                            try {
                                summary = reportsRepository.summary(from = from, to = to)
                            } catch (e: Exception) {
                                error = e.message ?: "Could not load report"
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Load Summary")
                }
            }
        }

        if (loading) {
            CircularProgressIndicator()
        }
        error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        summary?.let { report ->
            Text("Total reminders: ${report.total}", style = MaterialTheme.typography.titleMedium)
            Text("By Status", style = MaterialTheme.typography.titleSmall)
            report.byStatus.entries.forEach { entry ->
                Text("${entry.key}: ${entry.value}")
            }
            Text("By Type", style = MaterialTheme.typography.titleSmall)
            report.byType.entries.forEach { entry ->
                Text("${entry.key}: ${entry.value}")
            }
        }
    }
}
