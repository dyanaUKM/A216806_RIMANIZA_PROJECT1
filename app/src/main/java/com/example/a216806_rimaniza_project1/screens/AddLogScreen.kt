package com.example.a216806_rimaniza_project1.screens

// FORM INPUT: tambah appointment BARU atau EDIT appointment yang dah ada.
// editLogId = null  -> mode tambah (borang kosong)
// editLogId = nombor -> mode edit (borang diisi dengan data lama)
// Validation buat dalam ViewModel. Screen ni cuma tunjuk error bawah setiap kotak.

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216806_rimaniza_project1.AppointmentErrors
import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.PinkPanel
import com.example.a216806_rimaniza_project1.formatDate
import com.example.a216806_rimaniza_project1.todayNoon
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddLogScreen(
    viewModel: BumpTrackerViewModel,
    editLogId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current

    // Kalau edit, ambik log lama untuk isi borang.
    val oldLog = editLogId?.let { viewModel.findLog(it) }
    val isEdit = oldLog != null

    // State borang. Mula kosong (input user), kecuali mode edit.
    var title by rememberSaveable { mutableStateOf(oldLog?.title ?: "") }
    var place by rememberSaveable { mutableStateOf(oldLog?.place ?: "") }
    var dateMillis by rememberSaveable { mutableLongStateOf(oldLog?.dateMillis ?: todayNoon()) }
    var time by rememberSaveable { mutableStateOf(oldLog?.time ?: "") }
    var notes by rememberSaveable { mutableStateOf(oldLog?.notes ?: "") }

    // Error setiap kotak (datang dari ViewModel lepas tekan Save).
    var errors by remember { mutableStateOf(AppointmentErrors()) }

    // Buka kalendar untuk pilih tarikh appointment.
    fun openDatePicker() {
        val c = Calendar.getInstance().apply { timeInMillis = dateMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                dateMillis = Calendar.getInstance().apply {
                    set(year, month, day, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                errors = errors.copy(date = null)
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Buka jam untuk pilih masa appointment.
    fun openTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                }
                time = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(picked.time)
                errors = errors.copy(time = null)
            },
            9,
            0,
            false
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back") }

        Text(
            text = if (isEdit) "Edit Appointment" else "Add Appointment",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        PinkPanel {
            // isError = kotak jadi merah, supportingText = ayat error bawah kotak
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errors = errors.copy(title = null) },
                label = { Text("Appointment") },
                isError = errors.title != null,
                supportingText = { errors.title?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = place,
                onValueChange = { place = it; errors = errors.copy(place = null) },
                label = { Text("Clinic / hospital") },
                isError = errors.place != null,
                supportingText = { errors.place?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Date", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { openDatePicker() }, modifier = Modifier.fillMaxWidth()) {
                Text("📅  ${formatDate(dateMillis)}")
            }
            errors.date?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Text("Time", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { openTimePicker() }, modifier = Modifier.fillMaxWidth()) {
                Text("🕒  ${time.ifBlank { "Pick a time" }}")
            }
            errors.time?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    // Hantar ke ViewModel. Dia check & simpan. Kalau ok, keluar dari screen.
                    errors = viewModel.saveAppointment(editLogId, title, place, dateMillis, time, notes)
                    if (errors.isValid) onSaved()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEdit) "Update appointment" else "Save appointment")
            }
        }
    }
}
