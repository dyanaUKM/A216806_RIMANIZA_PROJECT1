package com.example.a216806_rimaniza_project1.screens

// SUMMARY LIST: semua log user yang tengah login.
// Filter, carian & susunan dibuat dalam ViewModel (shownRecords).

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216806_rimaniza_project1.BumpScreen
import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.HealthLog
import com.example.a216806_rimaniza_project1.LogType
import com.example.a216806_rimaniza_project1.PinkPanel
import com.example.a216806_rimaniza_project1.RecordSort
import com.example.a216806_rimaniza_project1.formatDate
import com.example.a216806_rimaniza_project1.warningSignsIn

@Composable
fun RecordsScreen(
    viewModel: BumpTrackerViewModel,
    onNavigate: (String) -> Unit
) {
    // Guest takde rekod sendiri, so suruh login.
    if (!viewModel.isLoggedIn) {
        PinkPanel {
            Text("Log in to see your records", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Button(onClick = { onNavigate(BumpScreen.Login.route) }, modifier = Modifier.fillMaxWidth()) {
                Text("Log in")
            }
        }
        return
    }

    val logs = viewModel.myLogs

    // Ringkasan berapa banyak log
    PinkPanel {
        Text(
            text = "${logs.count { it.type == LogType.Appointment }} appointments  •  " +
                    "${logs.count { it.type == LogType.Symptom }} symptom logs",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }

    // Kotak carian
    OutlinedTextField(
        value = viewModel.recordSearch,
        onValueChange = { viewModel.recordSearch = it },
        label = { Text("Search records") },
        singleLine = true,
        trailingIcon = {
            if (viewModel.recordSearch.isNotEmpty()) {
                TextButton(onClick = { viewModel.recordSearch = "" }) { Text("Clear") }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    // Filter jenis (null = All) + susunan
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = viewModel.recordFilter == null,
            onClick = { viewModel.recordFilter = null },
            label = { Text("All") }
        )
        LogType.entries.forEach { type ->
            FilterChip(
                selected = viewModel.recordFilter == type,
                onClick = { viewModel.recordFilter = type },
                label = { Text(type.label) }
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RecordSort.entries.forEach { sort ->
            FilterChip(
                selected = viewModel.recordSort == sort,
                onClick = { viewModel.recordSort = sort },
                label = { Text(sort.label) }
            )
        }
    }

    val shown = viewModel.shownRecords

    if (shown.isEmpty()) {
        Text(
            if (viewModel.recordSearch.isNotBlank()) "No match found." else "No records yet."
        )
    }

    shown.forEach { log ->
        LogCard(
            log = log,
            hasWarning = warningSignsIn(log.symptoms).isNotEmpty(),
            onClick = { onNavigate(BumpScreen.LogDetail.logDetailRoute(log.id)) }
        )
    }
}

@Composable
private fun LogCard(log: HealthLog, hasWarning: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = log.type.label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(log.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            val dateLine = if (log.time.isNotBlank()) "${formatDate(log.dateMillis)}  •  ${log.time}"
            else formatDate(log.dateMillis)
            Text(dateLine)

            if (log.place.isNotBlank()) Text("📍 ${log.place}")
            if (log.symptoms.isNotEmpty()) Text(log.symptoms.joinToString(", "))
            if (hasWarning) {
                Text("⚠ Includes warning signs", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
            if (log.type == LogType.Appointment && log.isDone) {
                Text("✓ Attended", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
