package com.example.a216806_rimaniza_project1

// Alat kehamilan: latihan, berat badan, kick counter dan lain-lain.

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
// Semua tools ambil dan kemas kini data melalui ViewModel.
fun ToolsScreen(viewModel: BumpTrackerViewModel) {

    // Tool mana yang tengah dibuka ("" = takde).
    var openTool by rememberSaveable {
        mutableStateOf("")
    }

    // Special Offer
    PinkPanel {
        Text(
            text = "SPECIAL OFFER",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text("Take care of yourself 💗")
    }

    // Breathing Exercise
    ToolPanel(
        emoji = "🌿",
        title = "Take a moment and breathe",
        action = "Start",
        key = "breathe",
        openTool = openTool,
        onClick = {
            openTool = if (openTool == "breathe") "" else "breathe"
        }
    )

    if (openTool == "breathe") {
        PinkPanel {
            Text("Breathe in 4s, breathe out 4s. Repeat.")
        }
    }

    // Maternity Notes
    ToolPanel(
        emoji = "📝",
        title = "Maternity Notes",
        action = "View notes",
        key = "notes",
        openTool = openTool,
        onClick = {
            openTool = if (openTool == "notes") "" else "notes"
        }
    )

    if (openTool == "notes") {
        PinkPanel {
            // Nota ni user save dekat Home, kita baca daripada ViewModel yang sama.
            val journal = viewModel.savedJournal
            if (journal.note.isBlank()) {
                Text("No note yet.")
            } else {
                Text(journal.note, fontWeight = FontWeight.SemiBold)
                Text("📅 ${journal.date}  🕒 ${journal.time}")
            }
        }
    }

    // Pelvic Floor Exercise
    ToolPanel(
        emoji = "🧘",
        title = "Pelvic floor exercises",
        action = "Learn more",
        key = "exercise",
        openTool = openTool,
        onClick = {
            openTool = if (openTool == "exercise") "" else "exercise"
        }
    )

    if (openTool == "exercise") {
        PinkPanel {
            Text("Tighten, hold, then relax. Repeat 10 times.")
        }
    }

    // Weight Monitor
    PinkPanel {
        Text("⚖️ Weight monitor", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = viewModel.weightInput,
            onValueChange = { viewModel.weightInput = it },
            label = { Text("Weight (kg)") },
            enabled = viewModel.isLoggedIn,   // guest preview je
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            // Nak save berat kena login dulu.
            onClick = { if (viewModel.requireLogin()) viewModel.saveWeight() },
            enabled = viewModel.weightInput.isNotBlank()
        ) {
            Text(if (viewModel.weightRecords.isEmpty()) "Save weight" else "Update weight")
        }
        viewModel.latestWeight?.let { Text("Latest: $it kg") }
        viewModel.weightChange?.let { change ->
            Text("${if (change >= 0) "+" else ""}${"%.1f".format(change)} kg since first entry")
        }
    }

    // Baby Movement Counter
    PinkPanel {
        Text("👣 Baby movement counter", style = MaterialTheme.typography.titleLarge)
        Text("Count: ${viewModel.kickCount}", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { if (viewModel.requireLogin()) viewModel.addKick() }) { Text("+ Movement") }
            OutlinedButton(onClick = { if (viewModel.requireLogin()) viewModel.resetKicks() }) { Text("Reset") }
        }
        Text("Fewer movements? Call your clinic.", style = MaterialTheme.typography.bodySmall)
    }

    // Pregnancy Week Tracker
    PinkPanel {
        Text(
            text = "Pregnancy week tracker",
            style = MaterialTheme.typography.titleLarge
        )

        Text("Current week: ${viewModel.currentWeek}")

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = { viewModel.previousWeek() }) {
                Text("Previous")
            }

            Button(onClick = { viewModel.nextWeek() }) {
                Text("Next")
            }
        }
    }
}

// Reusable card for Tools
@Composable
private fun ToolPanel(
    emoji: String,
    title: String,
    action: String,
    key: String,
    openTool: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.headlineLarge
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (openTool == key) "Close" else action,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}