package com.example.a216806_rimaniza_project1

import com.example.a216806_rimaniza_project1.screens.*
import com.example.a216806_rimaniza_project1.components.*

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import com.example.a216806_rimaniza_project1.ui.theme.A216806_RIMANIZA_PROJECT1Theme

// =====================================================
// MAIN ACTIVITY
// =====================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            A216806_RIMANIZA_PROJECT1Theme {
                BumpTrackerApp()
            }
        }
    }
}

// =====================================================
// NAVIGATION + SHARED VIEWMODEL
// =====================================================

@Composable
// NavHost yang decide screen mana nak buka. Semua screen guna ViewModel yang SAMA.
fun BumpTrackerApp() {
    val navController = rememberNavController()
    val viewModel: BumpTrackerViewModel = viewModel()

    // Tekan menu, terus pergi screen yang user pilih.
    fun navigateTo(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    // Panggil ni lepas login / register / tekan "continue as guest".
    fun finishAuth() {
        // Admin: terus ke screen Articles admin, buang semua screen lama dari back stack.
        if (viewModel.isAdmin) {
            navController.navigate(BumpScreen.AdminArticles.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
            return
        }

        val homeInStack = runCatching {
            navController.getBackStackEntry(BumpScreen.Home.route)
        }.isSuccess

        if (homeInStack) {
            // Kalau user datang dari screen lain (contoh tadi tekan Add to Favorites),
            // buang Register & Login, lepas tu balik ke screen tadi.
            navController.popBackStack(BumpScreen.Register.route, inclusive = true)
            navController.popBackStack(BumpScreen.Login.route, inclusive = true)
        } else {
            // Kalau Login tu screen pertama, pergi Home dan buang Login dari back stack.
            navController.navigate(BumpScreen.Home.route) {
                popUpTo(BumpScreen.Login.route) { inclusive = true }
            }
        }
    }

    // Admin logout (dari Settings) -> balik ke Login, buang screen admin dari back stack.
    var wasAdmin by remember { mutableStateOf(false) }
    LaunchedEffect(viewModel.isAdmin) {
        if (wasAdmin && !viewModel.isAdmin) {
            navController.navigate(BumpScreen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
        wasAdmin = viewModel.isAdmin
    }

    // ---------- SNACKBAR ----------
    // Bila ViewModel set userMessage, kita tunjuk Snackbar kat bawah, lepas tu kosongkan.
    val snackbarHostState = remember { SnackbarHostState() }
    val message = viewModel.userMessage
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)   // tunggu sampai Snackbar hilang
            viewModel.messageShown()                   // baru kosongkan
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // App start kat Login. User boleh login, daftar, atau masuk jadi guest.
        // Transition: screen baru masuk dari kanan sambil fade, balik (back) masuk dari kiri.
        NavHost(
            navController = navController,
            startDestination = BumpScreen.Login.route,
            enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 } },
            exitTransition = { fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { -it / 4 } },
            popEnterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 } },
            popExitTransition = { fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { it / 4 } }
        ) {

            // ---------- Akaun ----------
            composable(BumpScreen.Login.route) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = ::finishAuth,
                    onContinueAsGuest = ::finishAuth,
                    onCreateAccount = { navigateTo(BumpScreen.Register.route) }
                )
            }
            composable(BumpScreen.Register.route) {
                RegisterScreen(
                    viewModel = viewModel,
                    onRegisterSuccess = ::finishAuth,
                    onBack = { navController.navigateUp() }
                )
            }

            // ---------- Menu utama (ada bottom bar) ----------
            composable(BumpScreen.Home.route) {
                HomeScreen(viewModel = viewModel, onNavigate = ::navigateTo)
            }
            composable(BumpScreen.Calendar.route) {
                BumpMenuScreen("Calendar", BumpScreen.Calendar.route, viewModel, ::navigateTo)
            }
            composable(BumpScreen.Tools.route) {
                BumpMenuScreen("Tools", BumpScreen.Tools.route, viewModel, ::navigateTo)
            }
            composable(BumpScreen.Checklists.route) {
                BumpMenuScreen("Checklists", BumpScreen.Checklists.route, viewModel, ::navigateTo)
            }
            composable(BumpScreen.Settings.route) {
                BumpMenuScreen("Settings", BumpScreen.Settings.route, viewModel, ::navigateTo)
            }

            // ---------- Ciri Project 1 ----------
            // navigateUp(): buang screen ni dari back stack, balik ke screen sebelum.
            composable(BumpScreen.HealthCheck.route) {
                BumpMenuScreen(
                    "Health Check", BumpScreen.HealthCheck.route, viewModel, ::navigateTo,
                    onBack = { navController.navigateUp() }
                )
            }
            composable(BumpScreen.Records.route) {
                BumpMenuScreen(
                    "My Records", BumpScreen.Records.route, viewModel, ::navigateTo,
                    onBack = { navController.navigateUp() }
                )
            }
            // Satu screen untuk ADD dan EDIT. logId = -1 maksudnya tambah baru.
            composable(
                route = "${BumpScreen.AddLog.route}?logId={logId}",
                arguments = listOf(navArgument("logId") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { entry ->
                val logId = entry.arguments?.getInt("logId") ?: -1
                val editId = if (logId == -1) null else logId
                AddLogScreen(
                    viewModel = viewModel,
                    editLogId = editId,
                    onBack = { navController.navigateUp() },
                    onSaved = {
                        if (editId != null) {
                            // Edit: balik ke Log Detail (data dah update)
                            navController.navigateUp()
                        } else {
                            // Tambah baru: terus pergi My Records, buang AddLog dari back stack
                            navController.navigate(BumpScreen.Records.route) {
                                popUpTo("${BumpScreen.AddLog.route}?logId={logId}") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            // ID log hantar ikut route, sama je macam artikel.
            composable("${BumpScreen.LogDetail.route}/{logId}") { entry ->
                val logId = entry.arguments?.getString("logId")?.toIntOrNull() ?: -1
                LogDetailScreen(
                    logId = logId,
                    viewModel = viewModel,
                    onBack = { navController.navigateUp() },
                    onEdit = { id -> navigateTo(BumpScreen.AddLog.editLogRoute(id)) }
                )
            }

            // ---------- Artikel ----------
            // ID artikel dihantar melalui URL route, kemudian kita ambil balik kat sini.
            composable("${BumpScreen.Article.route}/{articleId}") { entry ->
                val articleId = entry.arguments?.getString("articleId").orEmpty()
                ArticleScreen(
                    id = articleId,
                    viewModel = viewModel,
                    onBack = { navController.navigateUp() },
                    onOpenArticle = { id -> navigateTo(BumpScreen.Article.articleRoute(id)) }
                )
            }
            // ---------- Admin (rangka sama macam menu user) ----------
            composable(BumpScreen.AdminArticles.route) {
                BumpMenuScreen("Articles", BumpScreen.AdminArticles.route, viewModel, ::navigateTo)
            }
            composable(BumpScreen.AdminUsers.route) {
                BumpMenuScreen("Users", BumpScreen.AdminUsers.route, viewModel, ::navigateTo)
            }
            composable(BumpScreen.Favorites.route) {
                FavoritesScreen(
                    viewModel = viewModel,
                    onOpenArticle = { id -> navigateTo(BumpScreen.Article.articleRoute(id)) },
                    onBack = { navController.navigateUp() }
                )
            }
        }

        // Snackbar duduk atas bottom bar (sebab tu padding bawah 110dp).
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 110.dp)
        )
    } // tutup Box

    // Dialog ni keluar atas mana-mana screen bila guest cuba buat benda yang kena login.
    if (viewModel.showLoginPrompt) {
        LoginRequiredDialog(
            onLogin = {
                viewModel.dismissLoginPrompt()
                navigateTo(BumpScreen.Login.route)
            },
            onDismiss = { viewModel.dismissLoginPrompt() }
        )
    }
}

// =====================================================
// PREVIEW
// =====================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun PreviewBumpTrackerApp() {

    A216806_RIMANIZA_PROJECT1Theme {
        BumpTrackerApp()
    }
}