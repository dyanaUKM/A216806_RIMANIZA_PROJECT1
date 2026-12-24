package com.example.a216806_rimaniza_project1.screens

// ITEM DETAIL: tunjuk satu log. Boleh edit, tanda dah pergi, atau delete.
// Apa yang ubah kat sini terus nampak kat My Records & Home (ViewModel sama).

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.LogType
import com.example.a216806_rimaniza_project1.PinkPanel
import com.example.a216806_rimaniza_project1.formatDate
import com.example.a216806_rimaniza_project1.warningSignsIn

@Composable
fun LogDetailScreen(
    logId: Int,
    viewModel: BumpTrackerViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit
) {
    // Cari log guna ID yang datang dari route.
    val log = viewModel.findLog(logId)
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back") }

        if (log == null) {
            Text("Record not found")
        } else {

            Text(
                text = log.type.label.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(log.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            PinkPanel {
                Text("📅 Date: ${formatDate(log.dateMillis)}")
                if (log.time.isNotBlank()) Text("🕒 Time: ${log.time}")
                if (log.place.isNotBlank()) Text("📍 Place: ${log.place}")
                if (log.symptoms.isNotEmpty()) {
                    Text("Symptoms:", fontWeight = FontWeight.SemiBold)
                    log.symptoms.forEach { Text("• $it") }
                }
                Text("Notes: ${log.notes.ifBlank { "-" }}")
            }

            // Kalau ada tanda bahaya (untuk log simptom)
            val warnings = warningSignsIn(log.symptoms)
            if (warnings.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "⚠ Warning signs: ${warnings.joinToString(", ")}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Butang khas untuk appointment: edit & tanda attended
            if (log.type == LogType.Appointment) {
                Button(
                    onClick = { viewModel.toggleAppointmentDone(log.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (log.isDone) "Mark as not attended" else "✓ Mark as attended")
                }
                OutlinedButton(onClick = { onEdit(log.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text("✎ Edit appointment")
                }
            }

            OutlinedButton(onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Delete record")
            }
        }
    }

    if (showDeleteDialog && log != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this record?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteLog(log.id)
                    onBack()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
