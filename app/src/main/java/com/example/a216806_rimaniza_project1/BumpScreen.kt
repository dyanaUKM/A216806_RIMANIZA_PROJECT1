package com.example.a216806_rimaniza_project1

// Nama projek ni keluar kecil-kecil kat bawah Settings (VSR nak nama projek nampak).
// Format: NoMatrik_Nama_Instructor
const val PROJECT_NAME = "A216806_RIMANIZA_Project1"

// Semua nama route kita kumpul kat sini, macam cara enum dalam codelab.
enum class BumpScreen(val route: String) {
    // Bahagian akaun
    Login("login"),
    Register("register"),

    // Menu utama (yang ada bottom bar)
    Home("home"),
    Calendar("calendar"),
    Tools("tools"),
    Checklists("checklists"),
    Settings("settings"),

    // Benda baru untuk Project 1
    HealthCheck("health_check"),
    Records("records"),
    AddLog("add_log"),
    LogDetail("log_detail"),

    // Bahagian artikel
    Favorites("favorites"),
    Article("article"),

    // Screen admin (bottom bar sendiri: Articles, Users, Settings)
    AdminArticles("admin_articles"),
    AdminUsers("admin_users");

    // Article ada ID sendiri, jadi route dia ada bahagian tambahan.
    fun articleRoute(id: String): String = "${Article.route}/$id"

    // Sama macam artikel: "log_detail/3" maksudnya buka log ID 3.
    fun logDetailRoute(id: Int): String = "${LogDetail.route}/$id"

    // Edit appointment guna screen AddLog yang sama: "add_log?logId=3".
    // Tanda ? maksudnya argument ni OPTIONAL (takde = mode tambah baru).
    fun editLogRoute(id: Int): String = "${AddLog.route}?logId=$id"
}