package com.example.a216806_rimaniza_project1.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

// Dialog untuk guest: suruh login dulu sebelum save apa-apa.
@Composable
fun LoginRequiredDialog(
    onLogin: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Please log in to continue") },
        text = {
            Text("Guests can only preview the app.")
        },
        confirmButton = {
            TextButton(onClick = onLogin) { Text("Log in") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Not now") }
        }
    )
}
