
package com.example.a216806_rimaniza_project1.screens

// HOME MENU: tunjuk minggu, shortcut ke ciri utama, dengan appointment seterusnya.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.a216806_rimaniza_project1.BumpScreen
import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.HealthLog
import com.example.a216806_rimaniza_project1.PinkPanel
import com.example.a216806_rimaniza_project1.components.*
import com.example.a216806_rimaniza_project1.formatDate

@Composable
fun HomeScreen(
    viewModel: BumpTrackerViewModel,
    onNavigate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 40.dp,
                    bottom = 110.dp
                )
        ) {
            HeaderSection(
                currentWeek = viewModel.currentWeek,
                dateRange = viewModel.weekDateRange,
                onPreviousWeek = {
                    viewModel.previousWeek()
                },
                onNextWeek = {
                    viewModel.nextWeek()
                }
            )

            WelcomeMessageCard(
                userName = viewModel.savedUserName,
                currentWeek = viewModel.currentWeek,
                onOpenArticle = { id ->
                    onNavigate(
                        BumpScreen.Article.articleRoute(id)
                    )
                }
            )

            OfferBanner()

            BabyCardRow(
                currentWeek = viewModel.currentWeek,
                babyName = viewModel.savedBabyName,
                dueDateText = viewModel.dueDateText,
                gestationalAgeText = viewModel.gestationalAgeText,
                pregnancyDayText = viewModel.pregnancyDayText
            )

            // ===== PROJECT 1: kad tambahan (UI asal kat atas tak usik pun) =====

            // Shortcut ke 3 ciri utama.
            QuickActionsCard(
                onAddLog = {
                    if (viewModel.requireLogin()) onNavigate(BumpScreen.AddLog.route)
                },
                onHealthCheck = {
                    // Guest pun boleh try Health Check.
                    onNavigate(BumpScreen.HealthCheck.route)
                },
                onRecords = {
                    if (viewModel.requireLogin()) onNavigate(BumpScreen.Records.route)
                }
            )

            // Appointment seterusnya, ambik dari My Records (data kongsi guna ViewModel).
            val next = viewModel.nextAppointment
            NextAppointmentCard(
                appointment = next,
                isLoggedIn = viewModel.isLoggedIn,
                onClick = {
                    if (next != null) {
                        onNavigate(BumpScreen.LogDetail.logDetailRoute(next.id))
                    } else if (viewModel.requireLogin()) {
                        onNavigate(BumpScreen.AddLog.route)
                    }
                }
            )

            FeedTitleRow(
                onOpenFavorites = {
                    onNavigate(BumpScreen.Favorites.route)
                }
            )

            PersonalNoteCard(
                noteInput = viewModel.noteInput,
                onNoteChange = {
                    viewModel.updateNote(it)
                },
                savedNote = viewModel.savedJournal.note,
                onSaveNote = { date, time ->
                    // Nak save nota kena login dulu.
                    if (viewModel.requireLogin()) viewModel.saveJournal(date, time)
                },
                savedJournalDate = viewModel.savedJournal.date,
                savedJournalTime = viewModel.savedJournal.time,
                enabled = viewModel.isLoggedIn
            )

            // Kiraan checklist dah siap dalam ViewModel
            val checklist = viewModel.checklistUiState
            ChecklistProgressCard(
                summary = checklist.summary,
                progress = checklist.progress,
                onOpenChecklist = {
                    onNavigate(BumpScreen.Checklists.route)
                }
            )
        }

        BottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            selectedRoute = BumpScreen.Home.route,
            onNavigate = onNavigate
        )
    }
}

@Composable
fun WelcomeMessageCard(
    userName: String,
    currentWeek: Int,
    onOpenArticle: (String) -> Unit
) {
    Spacer(modifier = Modifier.height(12.dp))

    PinkPanel {
        Text(
            // Guest takde nama, so keluar "Welcome to BumpTracker".
            text = if (userName.isNotBlank()) {
                "Welcome back, $userName! 💗"
            } else {
                "Welcome to BumpTracker! 💗"
            },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        InfoCardRow(
            currentWeek = currentWeek,
            onOpenArticle = onOpenArticle
        )
    }
}

// Tiga butang utama Project 1.
@Composable
fun QuickActionsCard(
    onAddLog: () -> Unit,
    onHealthCheck: () -> Unit,
    onRecords: () -> Unit
) {
    Spacer(modifier = Modifier.height(12.dp))

    PinkPanel {
        Text(
            text = "Quick actions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton("➕\nAppointment", onAddLog, Modifier.weight(1f))
            QuickActionButton("🩺\nHealth check", onHealthCheck, Modifier.weight(1f))
            QuickActionButton("📋\nMy records", onRecords, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickActionButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )
    }
}

// Kad appointment seterusnya. Tekan: buka detail, atau tambah appointment kalau takde lagi.
@Composable
fun NextAppointmentCard(
    appointment: HealthLog?,
    isLoggedIn: Boolean,
    onClick: () -> Unit
) {
    Spacer(modifier = Modifier.height(12.dp))

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "NEXT APPOINTMENT",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (appointment != null) {
                Text(appointment.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${formatDate(appointment.dateMillis)}  •  ${appointment.time}")
                if (appointment.place.isNotBlank()) Text("📍 ${appointment.place}")
                Text("Tap to view details", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            } else {
                Text(
                    if (isLoggedIn) "No upcoming appointment" else "Track your antenatal visits",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (isLoggedIn) "Tap to add one" else "Log in to add appointments",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ChecklistProgressCard(
    summary: String,
    progress: Float,
    onOpenChecklist: () -> Unit
) {
    Spacer(modifier = Modifier.height(12.dp))

    PinkPanel {
        Text(
            text = "My Checklist Progress",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = summary,
            style = MaterialTheme.typography.bodyLarge
        )

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        )

        Button(
            onClick = onOpenChecklist,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Checklist")
        }
    }
}
