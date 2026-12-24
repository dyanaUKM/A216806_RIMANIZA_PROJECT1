package com.example.a216806_rimaniza_project1

// Dekat sini kita tunjuk gambar, cerita artikel, dan artikel lain yang boleh dibaca.

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
// Cari artikel yang user tekan tadi.
fun ArticleScreen(
    id: String,
    viewModel: BumpTrackerViewModel,
    onBack: () -> Unit,
    onOpenArticle: (String) -> Unit) {
    val article = viewModel.findArticle(id)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        if (article == null) {
            Text("Article not found")
        } else {
            Text(article.title, style = MaterialTheme.typography.headlineMedium)
            ArticlePhoto(article)
            PinkPanel { Text(article.body, style = MaterialTheme.typography.bodyLarge) }
            if (viewModel.isAdmin) {
                // Admin tak save artikel, dia tengok berapa user dah save.
                Text("★ Saved by ${viewModel.saveCount(article.id)} user(s)", style = MaterialTheme.typography.titleMedium)
            } else {
                // Nak save favorite kena login dulu.
                Button(onClick = { if (viewModel.requireLogin()) viewModel.toggleFavorite(article.id) }) {
                    Text(if (viewModel.isFavorite(article.id)) "★ Remove Favorite" else "☆ Add to Favorites")
                }
            }
            Text("More in this topic", style = MaterialTheme.typography.titleLarge)
            viewModel.articles.filter { it.category == article.category && it.id != article.id }.forEach { related ->
                Card(onClick = { onOpenArticle(related.id) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(related.title, style = MaterialTheme.typography.titleMedium)
                        Text("Read article →", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
// Papar gambar artikel: gambar galeri (admin upload) kalau ada, kalau tak guna drawable.
fun ArticlePhoto(article: PregnancyArticle) {
    val modifier = Modifier.fillMaxWidth().height(190.dp)
    val bitmap = article.imageUri?.let { rememberUriBitmap(it) }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = "Article image", modifier = modifier, contentScale = ContentScale.Crop)
    } else {
        Image(painter = painterResource(id = article.imageRes), contentDescription = "Article image", modifier = modifier, contentScale = ContentScale.Crop)
    }
}

// Baca gambar dari Uri (galeri) jadi ImageBitmap. Kecilkan dulu supaya tak guna memori banyak.
@Composable
fun rememberUriBitmap(uri: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(uri) {
        runCatching {
            val parsed = Uri.parse(uri)
            // 1) Baca saiz je dulu
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            // 2) Kecilkan sampai lebar/tinggi bawah 1080px
            var sample = 1
            while (bounds.outWidth / sample > 1080 || bounds.outHeight / sample > 1080) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?.asImageBitmap()
        }.getOrNull()
    }
}
