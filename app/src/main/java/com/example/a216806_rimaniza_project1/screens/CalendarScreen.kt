package com.example.a216806_rimaniza_project1.screens

// Dekat sini user boleh tengok tarikh, warna trimester, dan tukar due date.

import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.PinkPanel
import android.app.DatePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
// Kita guna due date untuk tahu tarikh ni masuk trimester mana.
fun CalendarScreen(viewModel: BumpTrackerViewModel) {

    val today = remember {
        Calendar.getInstance()
    }

    var monthOffset by rememberSaveable {
        mutableIntStateOf(0)
    }

    var selectedDay by rememberSaveable {
        mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH))
    }

    var selectedMode by rememberSaveable {
        mutableStateOf("Month")
    }

    val displayed = remember(monthOffset) {
        (today.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }

    val monthName = remember(monthOffset) {
        SimpleDateFormat(
            "MMMM yyyy",
            Locale.ENGLISH
        ).format(displayed.time)
    }

    // Calendar Card
    PinkPanel {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    monthOffset--
                    selectedDay = 1
                }
            ) {
                Text("❮")
            }

            Text(
                text = monthName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    monthOffset++
                    selectedDay = 1
                }
            ) {
                Text("❯")
            }
        }

        // Week, Month, Year Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            listOf("Week", "Month", "Year").forEach { mode ->

                FilterChip(
                    selected = selectedMode == mode,
                    onClick = {
                        selectedMode = mode
                    },
                    label = {
                        Text(mode)
                    },
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
            }
        }

        if (selectedMode == "Year") {

            Text(
                text = "${displayed.get(Calendar.YEAR)}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                text = "Use ❮ ❯ to change month.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

        } else {

            // Days of the week
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("M", "T", "W", "T", "F", "S", "S")
                    .forEach { day ->

                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
            }

            val firstDay =
                (displayed.get(Calendar.DAY_OF_WEEK) + 5) % 7

            val daysInMonth =
                displayed.getActualMaximum(Calendar.DAY_OF_MONTH)

            val rowCount = if (selectedMode == "Week") {
                1
            } else {
                (firstDay + daysInMonth + 6) / 7
            }

            val weekStart = if (selectedMode == "Week") {
                (firstDay + selectedDay - 1) / 7 * 7
            } else {
                0
            }

            // Calendar dates
            repeat(rowCount) { row ->

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(7) { column ->

                        val day =
                            row * 7 + column + 1 -
                                    firstDay + weekStart

                        val valid = day in 1..daysInMonth

                        val isToday =
                            monthOffset == 0 &&
                                    day == today.get(Calendar.DAY_OF_MONTH)

                        val isSelected =
                            valid && day == selectedDay

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .padding(2.dp)
                                .background(
                                    color = if (valid) {
                                        val date = (displayed.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
                                        // ViewModel kira tarikh ni trimester berapa. Screen pilih warna je.
                                        when (viewModel.trimesterForDate(date.timeInMillis)) {
                                            1 -> MaterialTheme.colorScheme.primaryContainer
                                            2 -> MaterialTheme.colorScheme.inversePrimary
                                            3 -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    } else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = valid) {
                                    selectedDay = day
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Box(Modifier.fillMaxSize().border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)))
                            }
                            Text(
                                text = if (valid) {
                                    day.toString()
                                } else {
                                    ""
                                },
                                fontWeight = if (isToday || isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Previous and Next Week
            if (selectedMode == "Week") {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(
                        onClick = {
                            selectedDay =
                                (selectedDay - 7).coerceAtLeast(1)
                        }
                    ) {
                        Text("Previous week")
                    }

                    TextButton(
                        onClick = {
                            selectedDay =
                                (selectedDay + 7).coerceAtMost(daysInMonth)
                        }
                    ) {
                        Text("Next week")
                    }
                }
            }

            Text(
                text = "Selected: $selectedDay $monthName",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    PinkPanel {
        Text("Pregnancy timeline", style = MaterialTheme.typography.titleLarge)
        TrimesterLegend("Trimester 1 (wk 1–13)", MaterialTheme.colorScheme.primaryContainer)
        TrimesterLegend("Trimester 2 (wk 14–27)", MaterialTheme.colorScheme.inversePrimary)
        TrimesterLegend("Trimester 3 (wk 28–40)", MaterialTheme.colorScheme.tertiaryContainer)

        val due = viewModel.dueDateMillis
        Text(
            text = "Due date: ${viewModel.dueDateText}",
            fontWeight = FontWeight.SemiBold
        )

        val context = LocalContext.current
        Button(onClick = {
            // Nak tukar due date kena login dulu (sebab simpan dalam akaun).
            if (viewModel.requireLogin()) {
                val c = Calendar.getInstance().apply { timeInMillis = due }
                DatePickerDialog(context, { _, y, m, d ->
                    viewModel.updateDueDate(Calendar.getInstance().apply {
                        set(y, m, d, 12, 0, 0); set(Calendar.MILLISECOND, 0)
                    }.timeInMillis)
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
            }
        }) { Text("Set due date") }
    }
}

@Composable
private fun TrimesterLegend(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(18.dp).background(color, RoundedCornerShape(5.dp)).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(5.dp)))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}