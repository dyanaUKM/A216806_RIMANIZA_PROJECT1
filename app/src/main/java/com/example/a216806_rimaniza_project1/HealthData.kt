package com.example.a216806_rimaniza_project1

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Senarai simptom yang keluar kat Add Log dengan Health Check.
// Yang true tu tanda bahaya. App ni tak diagnose apa-apa tau,
// dia cuma suruh user call klinik je kalau ada tanda bahaya.
val symptomOptions = listOf(
    SymptomOption("Nausea or vomiting", false),
    SymptomOption("Tiredness", false),
    SymptomOption("Back pain", false),
    SymptomOption("Heartburn", false),
    SymptomOption("Trouble sleeping", false),
    SymptomOption("Mild swelling of feet", false),
    SymptomOption("Vaginal bleeding", true),
    SymptomOption("Severe headache", true),
    SymptomOption("Blurred vision", true),
    SymptomOption("Severe tummy pain", true),
    SymptomOption("Sudden swelling of face or hands", true),
    SymptomOption("Fever", true),
    SymptomOption("Fluid leaking from vagina", true),
    SymptomOption("Baby moving less than usual", true)
)

// PROCESSING: dari simptom yang user tick, ambik yang bahaya je.
fun warningSignsIn(selected: List<String>): List<String> =
    symptomOptions
        .filter { it.isWarningSign && it.name in selected }
        .map { it.name }

// Minggu 1-13 trimester 1, 14-27 trimester 2, 28-40 trimester 3. Senang je.
fun trimesterOf(week: Int): Int = when {
    week <= 13 -> 1
    week <= 27 -> 2
    else -> 3
}

// Tukar millis jadi tarikh yang orang boleh baca, contoh "19 Nov 2026".
fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(millis))

// Tarikh hari ni pukul 12 tengah hari, supaya tak lari tarikh sebab zon masa.
fun todayNoon(): Long = daysFromTodayNoon(0)

fun daysFromTodayNoon(days: Int): Long =
    Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, days)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

// Hari ni pukul 12 malam (00:00). Guna untuk cari appointment yang belum lepas.
fun startOfToday(): Long =
    Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
