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

// =====================================================
// 1. HEADER SECTION
// =====================================================

@Composable
fun HeaderSection(
    currentWeek: Int,
    dateRange: String,   // dikira dalam ViewModel ikut due date user
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        ArrowBox("<", onClick = onPreviousWeek)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = if (currentWeek == 1) "1 week" else "$currentWeek weeks",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Image(
                    painter = painterResource(
                        android.R.drawable.ic_menu_info_details
                    ),
                    contentDescription = "Info",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp)
                )
            }

            Crossfade(
                targetState = dateRange,
                animationSpec = tween(350),
                label = "Week Date Animation"
            ) { range ->
                Text(
                    text = range,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Current term",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "A216806",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        ArrowBox(">", onClick = onNextWeek)
    }
}

@Composable
fun ArrowBox(symbol: String, onClick: () -> Unit) {

    Card(
        modifier = Modifier.size(48.dp).clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inversePrimary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

// =====================================================
// 2. STORY CARDS
// =====================================================

@Composable
fun InfoCardRow(currentWeek: Int, onOpenArticle: (String) -> Unit = {}) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        InfoCard(
            imageRes = R.drawable.baby,
            title = "Your baby at week $currentWeek",
            onClick = { onOpenArticle("baby") },
            modifier = Modifier.weight(1f)
        )

        InfoCard(
            imageRes = R.drawable.bump,
            title = "All about you",
            onClick = { onOpenArticle("mother") },
            modifier = Modifier.weight(1f)
        )

        InfoCard(
            imageRes = R.drawable.nutrition,
            title = "Nutrition advice",
            onClick = { onOpenArticle("nutrition") },
            modifier = Modifier.weight(1f)
        )

        InfoCard(
            imageRes = R.drawable.tips,
            title = "Tips for your term",
            onClick = { onOpenArticle("tips") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun InfoCard(
    imageRes: Int,
    title: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(125.dp).clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            Image(
                painter = painterResource(imageRes),
                contentDescription = "$title image",
                contentScale = ContentScale.Crop,
                alpha = 0.82f,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer
                                    .copy(alpha = 0.95f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
        }
    }
}

// =====================================================
// 3. OFFER BANNER
// =====================================================

@Composable
fun OfferBanner() {
    var highlighted by remember { mutableStateOf(false) }
    val bannerColor by animateColorAsState(
        targetValue = if (highlighted)
            MaterialTheme.colorScheme.inversePrimary
        else
            MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(500),
        label = "Offer Banner Color"
    )
    val bannerScale by animateFloatAsState(
        targetValue = if (highlighted) 1.03f else 1f,
        animationSpec = tween(350),
        label = "Offer Banner Scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .height(72.dp)
            .graphicsLayer {
                scaleX = bannerScale
                scaleY = bannerScale
            }
            .clickable { highlighted = !highlighted },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = bannerColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "TODAY'S OFFER!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = "Unlock all the content for FREE",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// =====================================================
// 4. BABY CARDS - HORIZONTAL SCROLLING
// =====================================================

@Composable
fun BabyCardRow(
    currentWeek: Int,
    babyName: String = "",
    // Tiga teks ni dikira dalam ViewModel daripada due date yang user pilih.
    dueDateText: String,
    gestationalAgeText: String,
    pregnancyDayText: String
) {
    // Nama baby ni datang daripada Settings selepas user tekan Save.

    // Scroll state for Baby Card and Fruit Card
    val babyScrollState = rememberScrollState()
    var showFruitInfo by remember { mutableStateOf(false) }
    // Toggle between fetal term and day of pregnancy (Lab 2).
    var showPregnancyDay by remember { mutableStateOf(false) }
    val babyArrowRotation by animateFloatAsState(
        targetValue = if (showPregnancyDay) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "Baby Info Arrow Rotation"
    )
    val unlockScale by animateFloatAsState(
        targetValue = if (showFruitInfo) 1.12f else 1f,
        animationSpec = tween(300),
        label = "Unlock Button Scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .horizontalScroll(
                state = babyScrollState,
                enabled = true
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // FIRST CARD - YOUR BABY

        Card(
            modifier = Modifier
                .width(300.dp)
                .height(170.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.inversePrimary
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {

            Box(
                modifier = Modifier.fillMaxSize()
            ) {

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {

                    Text(
                        text = if (babyName.isNotBlank()) babyName else "Your baby",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Expected due date",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = dueDateText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )


                    Crossfade(
                        targetState = Triple(currentWeek, showPregnancyDay, gestationalAgeText),
                        animationSpec = tween(durationMillis = 400),
                        label = "Baby Info Crossfade"
                    ) { (_, showDay, _) ->
                        Column {
                            Text(
                                text = if (showDay) "Day of pregnancy" else "Fetal term",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Text(
                                text = if (showDay) pregnancyDayText else gestationalAgeText,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(44.dp)
                        .graphicsLayer { rotationZ = babyArrowRotation }
                        .clip(MaterialTheme.shapes.medium)
                        .background(
                            MaterialTheme.colorScheme.surface
                        )
                        .clickable { showPregnancyDay = !showPregnancyDay },
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "<>",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // SECOND CARD - FRUIT SIZE

        Card(
            modifier = Modifier
                .width(300.dp)
                .height(170.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.inversePrimary,
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.inversePrimary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "See what fruit size is\nyour fetus",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    // TAP TO SHOW FRUIT INFORMATION PREVIEW

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = unlockScale
                                scaleY = unlockScale
                            }
                            .clip(MaterialTheme.shapes.large)
                            .background(
                                MaterialTheme.colorScheme.surface
                            )
                            .clickable { showFruitInfo = !showFruitInfo }
                            .padding(
                                horizontal = 20.dp,
                                vertical = 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = if (showFruitInfo) "CLOSE" else "UNLOCK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    AnimatedVisibility(
                        visible = showFruitInfo,
                        enter = fadeIn(animationSpec = tween(400)),
                        exit = fadeOut(animationSpec = tween(300))
                    ) {
                        Text(
                            text = "Fruit size preview coming soon!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

// =====================================================
// 5. FEED / FAVORITES
// =====================================================

@Composable
fun FeedTitleRow(onOpenFavorites: () -> Unit = {}) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "Feed",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.clickable(onClick = onOpenFavorites),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Favorites",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Image(
                painter = painterResource(
                    android.R.drawable.btn_star_big_off
                ),
                contentDescription = "Favorites",
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(26.dp)
            )
        }
    }
}

// =====================================================
// 6. PERSONAL NOTE - STATE HOISTING + ANIMATION
// =====================================================

@Composable
fun PersonalNoteCard(
    noteInput: String,
    onNoteChange: (String) -> Unit,
    savedNote: String,
    onSaveNote: (String, String) -> Unit,
    savedJournalDate: String = "",
    savedJournalTime: String = "",
    enabled: Boolean = true   // false = guest, kotak jadi kelabu
) {

    var expanded by remember {
        mutableStateOf(true)
    }

    // Date and time selected for the pregnancy journal entry.
    val context = LocalContext.current
    val initialCalendar = remember { Calendar.getInstance() }
    var journalDate by remember {
        mutableStateOf(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(initialCalendar.time))
    }
    var journalTime by remember {
        mutableStateOf(SimpleDateFormat("hh:mm a", Locale.getDefault()).format(initialCalendar.time))
    }

    fun openDatePicker() {
        val now = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                journalDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(picked.time)
            },
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun openTimePicker() {
        val now = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                }
                journalTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(picked.time)
            },
            now.get(Calendar.HOUR_OF_DAY),
            now.get(Calendar.MINUTE),
            false
        ).show()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .animateContentSize(
                animationSpec = tween(durationMillis = 350)
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = !expanded
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Image(
                        painter = painterResource(
                            android.R.drawable.ic_menu_edit
                        ),
                        contentDescription = "Note",
                        modifier = Modifier.size(22.dp)
                    )

                    Text(
                        text = "PERSONAL NOTE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Text(
                    text = if (expanded) "▲" else "▼",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                text = "My Pregnancy Journal",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = !expanded
                    }
                    .padding(top = 8.dp)
            )

            if (expanded) {

                Text(
                    text = "Write down your thoughts or feelings today.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = "Journal date & time",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { openDatePicker() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(journalDate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { openTimePicker() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.inversePrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(journalTime, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = onNoteChange,
                    enabled = enabled,
                    label = {
                        Text(
                            text = "Write your note",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Button(
                    onClick = {
                        onSaveNote(journalDate, journalTime)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.inversePrimary,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.padding(top = 10.dp)
                ) {

                    Text(
                        text = "Save Note",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                if (savedNote.isNotEmpty()) {

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Text(
                        text = "Your Saved Note:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = listOf(savedJournalDate, savedJournalTime)
                            .filter { it.isNotEmpty() }
                            .joinToString("  •  "),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Text(
                        text = savedNote,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

