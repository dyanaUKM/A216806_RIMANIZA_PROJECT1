package com.example.a216806_rimaniza_project1

// Settings: akaun (login/logout), profile baby & preferences.

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

@Composable
// Settings guna state ViewModel supaya perubahan boleh dilihat di screen lain.
fun SettingsScreen(viewModel: BumpTrackerViewModel, onNavigate: (String) -> Unit) {

    // ---------- Akaun ----------
    PinkPanel {
        Text("My account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        val user = viewModel.currentUser
        if (user == null) {
            // Kalau guest
            Text("Log in for the best experience.")
            Button(onClick = { onNavigate(BumpScreen.Login.route) }, modifier = Modifier.fillMaxWidth()) {
                Text("Log in")
            }
            OutlinedButton(onClick = { onNavigate(BumpScreen.Register.route) }, modifier = Modifier.fillMaxWidth()) {
                Text("Create account")
            }
        } else {
            // Kalau dah login
            Text(
                if (user.isAdmin) "Admin • ${user.email}" else "Logged in as ${user.email}",
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                viewModel.userName,
                { viewModel.userName = it; viewModel.markProfileEdited() },
                label = { Text("Your name") },
                modifier = Modifier.fillMaxWidth()
            )
            if (!user.isAdmin) Text("Pregnancy week: ${viewModel.currentWeek}")
            OutlinedButton(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("Log out")
            }
        }
    }

    // Admin takde bahagian baby & preferences
    if (!viewModel.isAdmin) {
        // ---------- Baby ----------
        // Guest tak boleh isi bahagian ni: kotak & radio button jadi disable (kelabu).
        val canEdit = viewModel.isLoggedIn

        PinkPanel {
            Text("My baby", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = viewModel.babyName,
                onValueChange = { viewModel.babyName = it; viewModel.markProfileEdited() },
                label = { Text("Baby name (optional)") },
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            )
            listOf("Baby boy", "Baby girl", "I do not know yet").forEach { option ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = canEdit) { viewModel.babyGender = option; viewModel.markProfileEdited() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = viewModel.babyGender == option,
                        onClick = { viewModel.babyGender = option; viewModel.markProfileEdited() },
                        enabled = canEdit
                    )
                    Text(option)
                }
            }
        }

        // ---------- Preferences ----------
        PinkPanel {
            Text("Preferences", style = MaterialTheme.typography.titleLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("It's my first labour", modifier = Modifier.weight(1f))
                Switch(viewModel.firstLabour, onCheckedChange = { viewModel.firstLabour = it })
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("Reminders (preference)", modifier = Modifier.weight(1f))
                Switch(viewModel.reminders, onCheckedChange = { viewModel.reminders = it })
            }
            Text("Notifications are not enabled yet.", style = MaterialTheme.typography.bodySmall)
        }
    }

    // ---------- Save ----------
    PinkPanel {
        // Nak save profile kena login dulu.
        Button(onClick = { if (viewModel.requireLogin()) viewModel.saveProfile() }, modifier = Modifier.fillMaxWidth()) {
            Text("Save Settings")
        }
        if (viewModel.profileSaved) Text("Settings saved for this session.", color = MaterialTheme.colorScheme.primary)
    }

    // Nama projek, teks kecil je kat bawah sekali.
    Text(
        text = PROJECT_NAME,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}
