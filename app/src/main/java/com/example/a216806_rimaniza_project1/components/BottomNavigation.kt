package com.example.a216806_rimaniza_project1.components

import com.example.a216806_rimaniza_project1.*
import com.example.a216806_rimaniza_project1.screens.*

// Ini tempat app mula jalan dan kita susun cara nak pergi ke screen lain.
import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


import com.example.a216806_rimaniza_project1.ui.theme.A216806_RIMANIZA_PROJECT1Theme

@Composable
fun BottomBar(
    modifier: Modifier = Modifier,
    selectedRoute: String = BumpScreen.Home.route,
    onNavigate: (String) -> Unit = {},
    isAdmin: Boolean = false   // admin dapat menu Articles, Users, Settings
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(MaterialTheme.colorScheme.inversePrimary)
            .padding(top = 10.dp, bottom = 26.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isAdmin) {
            BottomItem(android.R.drawable.ic_menu_edit, "Articles",
                selectedRoute == BumpScreen.AdminArticles.route) { onNavigate(BumpScreen.AdminArticles.route) }
            BottomItem(android.R.drawable.ic_menu_myplaces, "Users",
                selectedRoute == BumpScreen.AdminUsers.route) { onNavigate(BumpScreen.AdminUsers.route) }
            BottomItem(android.R.drawable.ic_menu_preferences, "Settings",
                selectedRoute == BumpScreen.Settings.route) { onNavigate(BumpScreen.Settings.route) }
            return@Row
        }
        BottomItem(android.R.drawable.ic_menu_gallery, "Weeks",
            selectedRoute == BumpScreen.Home.route) { onNavigate(BumpScreen.Home.route) }
        BottomItem(android.R.drawable.ic_menu_my_calendar, "Calendar",
            selectedRoute == BumpScreen.Calendar.route) { onNavigate(BumpScreen.Calendar.route) }
        BottomItem(android.R.drawable.ic_menu_manage, "Tools",
            selectedRoute == BumpScreen.Tools.route) { onNavigate(BumpScreen.Tools.route) }
        BottomItem(android.R.drawable.ic_menu_agenda, "Checklists",
            selectedRoute == BumpScreen.Checklists.route) { onNavigate(BumpScreen.Checklists.route) }
        BottomItem(android.R.drawable.ic_menu_preferences, "Settings",
            selectedRoute == BumpScreen.Settings.route) { onNavigate(BumpScreen.Settings.route) }
    }
}

@Composable
fun BottomItem(
    iconRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = label,
            alpha = if (selected) 1f else 0.55f,
            modifier = Modifier.size(26.dp)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            fontWeight = if (selected)
                FontWeight.Bold
            else
                FontWeight.Medium,
            color = if (selected)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


