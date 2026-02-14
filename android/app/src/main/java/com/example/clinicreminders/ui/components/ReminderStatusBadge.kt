package com.example.clinicreminders.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.clinicreminders.models.ReminderStatus

@Composable
fun ReminderStatusBadge(status: ReminderStatus) {
    val (bg, fg) = when (status) {
        ReminderStatus.PENDING -> Color(0xFFFFF3CD) to Color(0xFF7A5A00)
        ReminderStatus.SENT -> Color(0xFFD1FAE5) to Color(0xFF065F46)
        ReminderStatus.FAILED -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
    }
    Text(
        text = status.name,
        color = fg,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
