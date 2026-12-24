package com.example.a216806_rimaniza_project1

// Senarai artikel yang user dah favorite; boleh baca atau remove.

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
// Tapis artikel yang ID-nya ada dalam senarai Favorites.
fun FavoritesScreen(viewModel: BumpTrackerViewModel, onOpenArticle: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        Text("My Favorites", style = MaterialTheme.typography.headlineLarge)
        val saved = viewModel.articles.filter { viewModel.isFavorite(it.id) }
        if (saved.isEmpty()) Text("No favorites yet.")
        saved.forEach { article ->
            PinkPanel {
                // guna imageRes, BUKAN imageName, sebab gambar datang dari R.drawable.
                ArticlePhoto(article)
                Text(article.title, style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onOpenArticle(article.id) }) { Text("Read") }
                    OutlinedButton(onClick = { viewModel.toggleFavorite(article.id) }) { Text("Remove") }
                }
            }
        }
    }
}
