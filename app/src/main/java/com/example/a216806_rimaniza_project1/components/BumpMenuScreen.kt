package com.example.a216806_rimaniza_project1

// Rangka screen menu: pilih Calendar, Tools, Checklists atau Settings.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216806_rimaniza_project1.components.BottomBar
import com.example.a216806_rimaniza_project1.screens.AdminArticlesScreen
import com.example.a216806_rimaniza_project1.screens.AdminUsersScreen
import com.example.a216806_rimaniza_project1.screens.CalendarScreen
import com.example.a216806_rimaniza_project1.screens.HealthCheckScreen
import com.example.a216806_rimaniza_project1.screens.RecordsScreen

@Composable
fun BumpMenuScreen(
    title: String,
    route: String,
    viewModel: BumpTrackerViewModel,
    onNavigate: (String) -> Unit,
    // Kalau ada onBack, keluar butang "← Back" atas tajuk. Kalau null, takde butang.
    onBack: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.surfaceContainerLow
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 40.dp,
                    bottom = 115.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Butang Back (untuk Health Check & My Records je)
            if (onBack != null) {
                TextButton(onClick = onBack) { Text("← Back") }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )

            // Display screen based on selected route
            when (route) {

                BumpScreen.Calendar.route -> {
                    CalendarScreen(viewModel)
                }

                BumpScreen.Tools.route -> {
                    ToolsScreen(viewModel)
                }

                BumpScreen.Checklists.route -> {
                    ChecklistsScreen(viewModel)
                }

                BumpScreen.Settings.route -> {
                    SettingsScreen(viewModel, onNavigate)
                }

                // Tambahan Project 1
                BumpScreen.HealthCheck.route -> {
                    HealthCheckScreen(viewModel, onNavigate)
                }

                BumpScreen.Records.route -> {
                    RecordsScreen(viewModel, onNavigate)
                }

                // Admin
                BumpScreen.AdminArticles.route -> {
                    AdminArticlesScreen(viewModel) { id -> onNavigate(BumpScreen.Article.articleRoute(id)) }
                }

                BumpScreen.AdminUsers.route -> {
                    AdminUsersScreen(viewModel)
                }
            }
        }

        // Original bottom navigation
        BottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            selectedRoute = route,
            onNavigate = onNavigate,
            isAdmin = viewModel.isAdmin
        )
    }
}

// Reusable pink card for all screens
@Composable
fun PinkPanel(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}