package com.example.a216806_rimaniza_project1.screens

// Screen ADMIN: upload artikel baru, tengok berapa orang save, dan tengok profile user.
// Dua screen ni guna rangka BumpMenuScreen yang sama (tajuk + bottom bar) macam user biasa.

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a216806_rimaniza_project1.ArticlePhoto
import com.example.a216806_rimaniza_project1.BumpTrackerViewModel
import com.example.a216806_rimaniza_project1.rememberUriBitmap
import com.example.a216806_rimaniza_project1.PinkPanel
import com.example.a216806_rimaniza_project1.PregnancyArticle
import com.example.a216806_rimaniza_project1.formatDate

// ================= ADMIN: ARTIKEL =================
@Composable
fun AdminArticlesScreen(viewModel: BumpTrackerViewModel, onOpenArticle: (String) -> Unit) {
    // Isi borang (sementara, belum publish) simpan dalam screen.
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(viewModel.articleCategories.first()) }
    var body by rememberSaveable { mutableStateOf("") }
    var imageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<PregnancyArticle?>(null) }

    // Buka Photo Picker (galeri). Tak perlu permission. Dapat Uri gambar yang dipilih.
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) imageUri = uri.toString()
    }

    // ---------- Upload artikel baru ----------
    PinkPanel {
        Text("Upload new article", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; error = null },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Pilih kategori. Artikel keluar bawah topik ni kat Home.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.articleCategories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        OutlinedTextField(
            value = body,
            onValueChange = { body = it; error = null },
            label = { Text("Content") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        // Gambar artikel (optional). Takde gambar -> guna gambar default ikut kategori.
        val currentUri = imageUri
        val preview = if (currentUri != null) rememberUriBitmap(currentUri) else null
        if (preview != null) {
            Image(
                bitmap = preview,
                contentDescription = "Selected image",
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentScale = ContentScale.Crop
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (imageUri == null) "Add image" else "Change image") }
            if (imageUri != null) {
                TextButton(onClick = { imageUri = null }) { Text("Remove") }
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = {
                // ViewModel check & simpan. Berjaya -> kosongkan borang.
                error = viewModel.addArticle(title, category, body, imageUri)
                if (error == null) { title = ""; body = ""; imageUri = null }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Publish") }
    }

    // ---------- Artikel yang admin upload + berapa orang save ----------
    val mine = viewModel.adminArticles
    Text(
        "My articles (${mine.size})",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    if (mine.isEmpty()) Text("No articles uploaded yet.")

    mine.forEach { article ->
        Card(modifier = Modifier.fillMaxWidth()) {
            ArticlePhoto(article)
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    article.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(article.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "★ Saved by ${viewModel.saveCount(article.id)} user(s)",
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenArticle(article.id) }) { Text("View") }
                    OutlinedButton(onClick = { deleteTarget = article }) { Text("Delete") }
                }
            }
        }
    }

    // Dialog sahkan padam
    deleteTarget?.let { article ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete this article?") },
            text = { Text("\"${article.title}\" will be removed for all users.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteArticle(article.id)
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

// ================= ADMIN: PROFILE USER =================
@Composable
fun AdminUsersScreen(viewModel: BumpTrackerViewModel) {
    val users = viewModel.regularUsers

    Text(
        "Registered users (${users.size})",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    if (users.isEmpty()) Text("No users yet.")

    users.forEach { user ->
        PinkPanel {
            Text(user.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(user.email, color = MaterialTheme.colorScheme.primary)
            Text("Baby name: ${user.babyName.ifBlank { "-" }}")
            Text("Due date: ${user.dueDateMillis?.let { formatDate(it) } ?: "Not set"}")
            Text("Records: ${viewModel.logCountFor(user.email)}  •  Favorites: ${viewModel.favoriteCountFor(user.email)}")
        }
    }
}
