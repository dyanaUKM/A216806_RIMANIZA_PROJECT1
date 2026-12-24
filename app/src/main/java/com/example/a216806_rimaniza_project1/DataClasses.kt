package com.example.a216806_rimaniza_project1

// Satu tempat untuk semua data class yang app ni guna.

// Satu task checklist yang USER tambah sendiri (bukan senarai tetap dalam kod).
// id = nombor unik, category = kumpulan yang user pilih.
data class ChecklistItem(
    val id: Int,
    val taskName: String,
    val category: String,
    val isCompleted: Boolean = false
)

// Semua yang Checklist screen perlukan, dah siap dikira dalam ViewModel.
data class ChecklistUiState(
    val groups: List<Pair<String, List<ChecklistItem>>> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val progress: Float = 0f,
    val summary: String = ""
)

// Simpan berat yang user masukkan dan masa dia save.
data class WeightRecord(val kilograms: Double, val recordedAt: Long)

// Simpan note, tarikh dan masa sekali.
data class NoteData(
    val note: String = "",
    val date: String = "",
    val time: String = ""
)

// Setiap artikel ada ID, kategori, tajuk, isi dan gambar.
data class PregnancyArticle(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val imageRes: Int,
    val addedByAdmin: Boolean = false,  // true = admin upload, bukan artikel asal
    val imageUri: String? = null        // gambar yang admin pilih dari galeri (kalau ada)
)

// =====================================================
// Tambahan Project 1
// =====================================================

// Akaun user. Simpan dalam ViewModel je, takde Room / Firebase.
// Nama baby & due date pun simpan dalam akaun, so bila login balik dia ada lagi.
data class UserAccount(
    val name: String,
    val email: String,
    val password: String,
    val babyName: String = "",
    val dueDateMillis: Long? = null,
    val isAdmin: Boolean = false   // admin ada screen sendiri (upload artikel, tengok user)
)

// Ada dua jenis log je: appointment dengan simptom.
enum class LogType(val label: String) {
    Appointment("Appointment"),
    Symptom("Symptom")
}

// Satu rekod dalam "My Records". ownerEmail tu untuk tahu log ni siapa punya.
data class HealthLog(
    val id: Int,
    val ownerEmail: String,
    val type: LogType,
    val title: String,
    val dateMillis: Long,
    val place: String = "",
    val time: String = "",
    val symptoms: List<String> = emptyList(),
    val notes: String = "",
    val isDone: Boolean = false
)

// Satu pilihan simptom. Kalau isWarningSign = true, maksudnya kena call klinik cepat.
data class SymptomOption(
    val name: String,
    val isWarningSign: Boolean
)

// Error untuk setiap kotak dalam borang appointment. null = takde error.
data class AppointmentErrors(
    val title: String? = null,
    val place: String? = null,
    val date: String? = null,
    val time: String? = null
) {
    val isValid: Boolean
        get() = title == null && place == null && date == null && time == null
}

// Susunan senarai My Records.
enum class RecordSort(val label: String) {
    Newest("Newest"),
    Oldest("Oldest")
}
