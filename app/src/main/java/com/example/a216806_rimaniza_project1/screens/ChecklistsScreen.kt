package com.example.a216806_rimaniza_project1

// Senarai semak: user TAMBAH task sendiri, tick bila siap, dan boleh padam.
// Semua kiraan (progress, kumpulan) dibuat dalam ViewModel -> checklistUiState.

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ChecklistsScreen(viewModel: BumpTrackerViewModel) {

    // Ambik semua yang dah siap dikira
    val uiState = viewModel.checklistUiState

    // Checklist progress
    PinkPanel {
        Text(
            text = "My Pregnancy Checklist",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(uiState.summary)
        LinearProgressIndicator(
            progress = { uiState.progress },
            modifier = Modifier.fillMaxWidth()
        )
        if (uiState.totalCount > 0) {
            TextButton(onClick = { viewModel.resetChecklist() }) {
                Text("Reset checklist")
            }
        }
    }

    // Tambah task baru (input user)
    PinkPanel {
        Text("Add a task", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = viewModel.newTaskInput,
            onValueChange = { viewModel.newTaskInput = it },
            label = { Text("Task") },
            enabled = viewModel.isLoggedIn,   // guest preview je
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Pilih kumpulan
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.checklistCategories.forEach { category ->
                FilterChip(
                    selected = viewModel.newTaskCategory == category,
                    onClick = { viewModel.newTaskCategory = category },
                    label = { Text(category) }
                )
            }
        }

        Button(onClick = { viewModel.addChecklistTask() }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Add task")
        }
    }

    // Senarai task ikut kumpulan
    uiState.groups.forEach { (heading, groupItems) ->
        PinkPanel {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            groupItems.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.toggleChecklistItem(item.id) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isCompleted,
                        onCheckedChange = { viewModel.toggleChecklistItem(item.id) }
                    )
                    Text(text = item.taskName, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.deleteChecklistItem(item.id) }) {
                        Text("✕")
                    }
                }
            }
        }
    }
}
