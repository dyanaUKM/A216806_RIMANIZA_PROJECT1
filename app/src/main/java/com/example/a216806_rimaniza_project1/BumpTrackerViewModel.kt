package com.example.a216806_rimaniza_project1

// SATU ViewModel untuk semua screen. Data simpan dalam memori je (takde Room/Firebase).
// Yang masuk sini: data + logic (kira, simpan, validate, filter). Screen papar je.

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class BumpTrackerViewModel : ViewModel() {

    // ===== Snackbar =====
    var userMessage by mutableStateOf<String?>(null)
        private set

    fun messageShown() { userMessage = null }

    // ===== Login / Register / Guest =====
    // Akaun demo + satu akaun ADMIN. Admin tak boleh daftar sendiri, so kena ada siap.
    private val users = mutableStateListOf(
        UserAccount("Aisyah", "demo@bump.com", "123456"),
        UserAccount("Admin", "admin@bump.com", "admin123", isAdmin = true)
    )

    var currentUser by mutableStateOf<UserAccount?>(null)
        private set
    val isLoggedIn get() = currentUser != null
    val isAdmin get() = currentUser?.isAdmin == true

    var showLoginPrompt by mutableStateOf(false)
        private set

    // Guest cuba buat benda yang kena login -> keluar dialog.
    fun requireLogin(): Boolean {
        if (!isLoggedIn) showLoginPrompt = true
        return isLoggedIn
    }

    fun dismissLoginPrompt() { showLoginPrompt = false }

    // null = berjaya, kalau tak return mesej error.
    fun login(email: String, password: String): String? {
        if (email.isBlank() || password.isBlank()) return "Please enter your email and password."

        val user = users.find { it.email.equals(email.trim(), true) }
            ?: return "No account found with this email."   // ← email tak wujud

        if (user.password != password) return "Incorrect password."   // ← password salah

        startSession(user)
        userMessage = if (user.isAdmin) "Logged in as admin" else "Welcome back, ${user.name}!"
        return null
    }
    // Register cuma untuk user biasa. Admin tak daftar, terus login guna akaun admin.
    fun register(name: String, email: String, password: String, confirm: String): String? {
        val cleanEmail = email.trim().lowercase()
        when {
            name.isBlank() -> return "Please enter your name."
            !cleanEmail.contains("@") || !cleanEmail.contains(".") -> return "Please enter a valid email."
            password.length < 6 -> return "Password must be at least 6 characters."
            password != confirm -> return "Passwords do not match."
            users.any { it.email == cleanEmail } -> return "This email is already registered."
        }
        val user = UserAccount(name.trim(), cleanEmail, password)
        users.add(user)
        startSession(user)
        userMessage = "Account created. Welcome, ${user.name}!"
        return null
    }

    private fun startSession(user: UserAccount) {
        currentUser = user
        userName = user.name
        babyName = user.babyName
        savedBabyName = user.babyName
        user.dueDateMillis?.let { dueDateMillis = it; isDemoDueDate = false }
        weekPreviewOffset = 0
        showLoginPrompt = false
    }

    fun logout() {
        currentUser = null
        resetPersonalData()
        userMessage = "Logged out"
    }

    private fun updateAccount(updated: UserAccount) {
        val index = users.indexOfFirst { it.email == updated.email }
        if (index >= 0) users[index] = updated
        currentUser = updated
    }

    // ===== Due date & minggu kehamilan =====
    // Due date demo sampai user pilih sendiri kat Calendar.
    var dueDateMillis by mutableStateOf(daysFromTodayNoon(280))
        private set
    var isDemoDueDate by mutableStateOf(true)
        private set
    private var weekPreviewOffset by mutableStateOf(0)

    // Hari ke berapa kehamilan (280 hari - hari lagi nak due).
    private val pregnancyDays get() = 280L - daysUntilDue

    val daysUntilDue get() = utcDay(dueDateMillis) - utcDay(System.currentTimeMillis())

    val calculatedPregnancyWeek get() = (Math.floorDiv(pregnancyDays, 7L) + 1).coerceIn(1L, 40L).toInt()
    val currentWeek get() = (calculatedPregnancyWeek + weekPreviewOffset).coerceIn(1, 40)
    val trimester get() = trimesterOf(calculatedPregnancyWeek)

    fun previousWeek() { if (currentWeek > 1) weekPreviewOffset-- }
    fun nextWeek() { if (currentWeek < 40) weekPreviewOffset++ }

    fun updateDueDate(millis: Long) {
        dueDateMillis = millis
        isDemoDueDate = false
        weekPreviewOffset = 0
        currentUser?.let { updateAccount(it.copy(dueDateMillis = millis)) }
        userMessage = "Due date updated"
    }

    // Teks untuk Home (ganti tarikh & "Today" yang dulu hardcoded).
    val dueDateText get() = formatDate(dueDateMillis)

    // Contoh "6 Nov - 12 Nov". Minggu 1 mula 280 hari sebelum due.
    val weekDateRange: String
        get() {
            val start = Calendar.getInstance().apply {
                timeInMillis = dueDateMillis
                add(Calendar.DAY_OF_YEAR, -280 + (currentWeek - 1) * 7)
            }
            val end = (start.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }
            val f = SimpleDateFormat("d MMM", Locale.ENGLISH)
            return "${f.format(start.time)} - ${f.format(end.time)}"
        }

    // Lebihan hari dalam minggu (0-6). Masa preview minggu lain, kira 0.
    private val extraDays get() = if (weekPreviewOffset == 0) Math.floorMod(pregnancyDays, 7L) else 0L
    val gestationalAgeText get() = "${currentWeek - 1}w ${extraDays}d"
    val pregnancyDayText get() = "Day ${(currentWeek - 1) * 7 + extraDays + 1}"

    // Calendar: tarikh ni trimester berapa? null = luar kehamilan.
    fun trimesterForDate(millis: Long): Int? {
        val day = 280L - (utcDay(dueDateMillis) - utcDay(millis))
        return if (day in 0L..279L) trimesterOf((day / 7 + 1).toInt()) else null
    }

    // Tukar tarikh jadi nombor hari (UTC) supaya beza hari tepat.
    private fun utcDay(millis: Long): Long {
        val local = Calendar.getInstance().apply { timeInMillis = millis }
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }
        return utc.timeInMillis / 86_400_000L
    }

    // ===== Health logs (appointment & simptom) =====
    private val allLogs = mutableStateListOf<HealthLog>()
    private var nextLogId = 1

    // Log milik user yang login je.
    val myLogs get() = allLogs.filter { it.ownerEmail == currentUser?.email }

    val nextAppointment
        get() = myLogs
            .filter { it.type == LogType.Appointment && !it.isDone && it.dateMillis >= startOfToday() }
            .minByOrNull { it.dateMillis }

    fun findLog(id: Int) = myLogs.find { it.id == id }

    // Add (editId = null) atau Edit. Check setiap kotak dulu.
    // Return errors: kalau isValid, maksudnya dah simpan.
    fun saveAppointment(
        editId: Int?, title: String, place: String, dateMillis: Long, time: String, notes: String
    ): AppointmentErrors {
        val email = currentUser?.email ?: return AppointmentErrors(title = "Please log in first")
        val errors = AppointmentErrors(
            title = if (title.isBlank()) "Enter the appointment name" else null,
            place = if (place.isBlank()) "Enter the clinic or hospital" else null,
            date = if (editId == null && dateMillis < startOfToday()) "Date cannot be in the past" else null,
            time = if (time.isBlank()) "Pick a time" else null
        )
        if (!errors.isValid) return errors

        if (editId == null) {
            allLogs.add(
                HealthLog(nextLogId++, email, LogType.Appointment, title.trim(), dateMillis,
                    place = place.trim(), time = time, notes = notes.trim())
            )
            userMessage = "Appointment saved"
        } else {
            // Data class tak boleh ubah terus, so ganti dengan copy().
            val i = allLogs.indexOfFirst { it.id == editId }
            if (i >= 0) allLogs[i] = allLogs[i].copy(
                title = title.trim(), place = place.trim(), dateMillis = dateMillis, time = time, notes = notes.trim()
            )
            userMessage = "Appointment updated"
        }
        return errors
    }

    fun addSymptomLog(symptoms: List<String>, dateMillis: Long, notes: String): String? {
        val email = currentUser?.email ?: return "Please log in first."
        if (symptoms.isEmpty()) return "Please tick at least one symptom."
        allLogs.add(
            HealthLog(nextLogId++, email, LogType.Symptom, "Symptom log", dateMillis,
                symptoms = symptoms, notes = notes.trim())
        )
        userMessage = "Symptom log saved"
        return null
    }

    fun toggleAppointmentDone(id: Int) {
        val i = allLogs.indexOfFirst { it.id == id }
        if (i < 0) return
        allLogs[i] = allLogs[i].copy(isDone = !allLogs[i].isDone)
        userMessage = if (allLogs[i].isDone) "Marked as attended" else "Marked as not attended"
    }

    fun deleteLog(id: Int) {
        allLogs.removeAll { it.id == id }
        userMessage = "Record deleted"
    }

    // ===== My Records: filter, carian & susunan =====
    var recordFilter by mutableStateOf<LogType?>(null)   // null = All
    var recordSort by mutableStateOf(RecordSort.Newest)
    var recordSearch by mutableStateOf("")

    val shownRecords: List<HealthLog>
        get() {
            val q = recordSearch.trim()
            val list = myLogs
                .filter { recordFilter == null || it.type == recordFilter }
                .filter { log ->
                    q.isEmpty() || log.title.contains(q, true) || log.place.contains(q, true) ||
                            log.notes.contains(q, true) || log.symptoms.any { it.contains(q, true) }
                }
            return if (recordSort == RecordSort.Newest) list.sortedByDescending { it.dateMillis }
            else list.sortedBy { it.dateMillis }
        }

    // ===== Personal note =====
    var noteInput by mutableStateOf("")
        private set
    var savedJournal by mutableStateOf(NoteData())
        private set

    fun updateNote(newNote: String) { noteInput = newNote }

    fun saveJournal(date: String, time: String) {
        if (noteInput.isBlank()) { userMessage = "Write something first"; return }
        savedJournal = NoteData(noteInput.trim(), date, time)
        userMessage = "Note saved"
    }

    // ===== Checklist (task dari input user) =====
    val checklistCategories = listOf("Daily care", "Appointments", "Preparation", "Wellbeing")
    private val checklistItems = mutableStateListOf<ChecklistItem>()
    private var nextTaskId = 1

    var newTaskInput by mutableStateOf("")
    var newTaskCategory by mutableStateOf(checklistCategories.first())

    // Semua kiraan checklist buat sekali kat sini.
    val checklistUiState: ChecklistUiState
        get() {
            val done = checklistItems.count { it.isCompleted }
            val total = checklistItems.size
            return ChecklistUiState(
                groups = checklistCategories
                    .map { cat -> cat to checklistItems.filter { it.category == cat } }
                    .filter { it.second.isNotEmpty() },
                completedCount = done,
                totalCount = total,
                progress = if (total > 0) done.toFloat() / total else 0f,
                summary = if (total == 0) "No tasks yet" else "$done of $total completed"
            )
        }

    fun addChecklistTask() {
        if (!requireLogin()) return
        val name = newTaskInput.trim()
        userMessage = when {
            name.isBlank() -> "Type a task first"
            checklistItems.any { it.taskName.equals(name, true) } -> "Task already exists"
            else -> {
                checklistItems.add(ChecklistItem(nextTaskId++, name, newTaskCategory))
                newTaskInput = ""
                "Task added"
            }
        }
    }

    fun toggleChecklistItem(id: Int) {
        if (!requireLogin()) return
        val i = checklistItems.indexOfFirst { it.id == id }
        if (i >= 0) checklistItems[i] = checklistItems[i].copy(isCompleted = !checklistItems[i].isCompleted)
    }

    fun deleteChecklistItem(id: Int) {
        if (!requireLogin()) return
        checklistItems.removeAll { it.id == id }
        userMessage = "Task deleted"
    }

    fun resetChecklist() {
        if (!requireLogin()) return
        checklistItems.indices.forEach { i -> checklistItems[i] = checklistItems[i].copy(isCompleted = false) }
    }

    // ===== Profile / Settings =====
    var userName by mutableStateOf("")
    var babyName by mutableStateOf("")
    var babyGender by mutableStateOf("I do not know yet")
    var firstLabour by mutableStateOf(true)
    var reminders by mutableStateOf(false)

    var profileSaved by mutableStateOf(false)
        private set
    var savedBabyName by mutableStateOf("")
        private set
    val savedUserName get() = currentUser?.name.orEmpty()

    fun saveProfile() {
        val user = currentUser ?: return
        val updated = user.copy(name = userName.trim().ifBlank { user.name }, babyName = babyName.trim())
        updateAccount(updated)
        userName = updated.name
        savedBabyName = updated.babyName
        profileSaved = true
        userMessage = "Settings saved"
    }

    fun markProfileEdited() { profileSaved = false }

    // ===== Tools: berat & pergerakan bayi =====
    var weightInput by mutableStateOf("")
    val weightRecords = mutableStateListOf<WeightRecord>()
    val latestWeight get() = weightRecords.lastOrNull()?.kilograms
    val weightChange
        get() = if (weightRecords.size >= 2) weightRecords.last().kilograms - weightRecords.first().kilograms else null

    fun saveWeight() {
        val kg = weightInput.toDoubleOrNull()
        if (kg == null || kg <= 0 || kg >= 500) { userMessage = "Enter a weight between 1 and 499 kg"; return }
        weightRecords.add(WeightRecord(kg, System.currentTimeMillis()))
        weightInput = ""
        userMessage = "Weight saved"
    }

    var kickCount by mutableStateOf(0)
        private set
    fun addKick() { kickCount++ }
    fun resetKicks() { kickCount = 0 }

    // ===== Artikel =====
    // Mula dengan artikel asal (Articles.kt), lepas tu admin boleh tambah.
    val articles = mutableStateListOf<PregnancyArticle>().apply { addAll(pregnancyArticles) }
    private var nextArticleId = 1

    val articleCategories = listOf("baby", "mother", "nutrition", "tips")

    fun findArticle(id: String) = articles.find { it.id == id }

    // ===== Favorites =====
    // Simpan (email, articleId) supaya admin boleh kira berapa ORANG save satu artikel.
    private val favorites = mutableStateListOf<Pair<String, String>>()

    fun isFavorite(id: String): Boolean {
        val email = currentUser?.email ?: return false
        return (email to id) in favorites
    }

    fun toggleFavorite(id: String) {
        val email = currentUser?.email ?: return
        val entry = email to id
        if (entry in favorites) { favorites.remove(entry); userMessage = "Removed from Favorites" }
        else { favorites.add(entry); userMessage = "Added to Favorites" }
    }

    // Berapa user yang save artikel ni (untuk admin).
    fun saveCount(articleId: String) = favorites.count { it.second == articleId }

    // ===== Admin =====
    // Artikel yang admin upload sendiri.
    val adminArticles get() = articles.filter { it.addedByAdmin }

    // Semua user biasa (bukan admin) untuk tengok profile.
    val regularUsers get() = users.filter { !it.isAdmin }

    // Kiraan ringkas untuk kad profile user.
    fun logCountFor(email: String) = allLogs.count { it.ownerEmail == email }
    fun favoriteCountFor(email: String) = favorites.count { it.first == email }

    // Upload artikel baru. null = berjaya, kalau tak return error.
    // imageUri = gambar dari galeri. null = guna gambar default ikut kategori.
    fun addArticle(title: String, category: String, body: String, imageUri: String?): String? {
        if (!isAdmin) return "Admin only."
        when {
            title.isBlank() -> return "Enter a title."
            body.trim().length < 20 -> return "Article must be at least 20 characters."
            articles.any { it.title.equals(title.trim(), true) } -> return "This title already exists."
        }
        articles.add(
            PregnancyArticle(
                id = "admin_${nextArticleId++}",
                category = category,
                title = title.trim(),
                body = body.trim(),
                imageRes = categoryImage(category),
                addedByAdmin = true,
                imageUri = imageUri
            )
        )
        userMessage = "Article published"
        return null
    }

    // Padam artikel admin, sekali dengan favorite yang berkaitan.
    fun deleteArticle(id: String) {
        if (!isAdmin) return
        articles.removeAll { it.id == id }
        favorites.removeAll { it.second == id }
        userMessage = "Article deleted"
    }

    // Gambar default kalau admin tak pilih gambar.
    private fun categoryImage(category: String) = when (category) {
        "baby" -> R.drawable.article_baby
        "mother" -> R.drawable.article_mother
        "nutrition" -> R.drawable.article_nutrition
        else -> R.drawable.article_tips
    }

    // ===== Kosongkan data bila logout =====
    private fun resetPersonalData() {
        noteInput = ""; savedJournal = NoteData()
        checklistItems.clear(); newTaskInput = ""
        recordFilter = null; recordSearch = ""; recordSort = RecordSort.Newest
        userName = ""; babyName = ""; savedBabyName = ""
        babyGender = "I do not know yet"; firstLabour = true; reminders = false; profileSaved = false
        dueDateMillis = daysFromTodayNoon(280); isDemoDueDate = true; weekPreviewOffset = 0
        weightInput = ""; weightRecords.clear(); kickCount = 0
    }
}
