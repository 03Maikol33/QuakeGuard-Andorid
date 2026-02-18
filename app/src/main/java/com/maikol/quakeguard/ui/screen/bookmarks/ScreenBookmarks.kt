package com.maikol.quakeguard.ui.screen.bookmarks


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.maikol.quakeguard.common.getFormattedTime
import com.maikol.quakeguard.domain.model.Earthquake

@Composable
fun ScreenBookmarks(
    viewModel: BookmarksViewModel = hiltViewModel(),
    onItemClick: (Earthquake) -> Unit = {}
) {
    val uiState = viewModel.uiState

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Terremoti Salvati",
            style = typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )

        // Usiamo un nome esplicito 'quake' nella lambda per evitare errori di 'it'
        val ids = uiState.items.map { quake -> quake.eventId.toString() }.toSet()

        ListContent(
            earthquakeList = uiState.items,
            bookmarkIds = ids,
            onBookmarkClick = { id -> viewModel.removeBookmark(id) },
            onItemClick = onItemClick
        )
    }
}

@Composable
fun ListContent(
    earthquakeList: List<Earthquake>,
    bookmarkIds: Set<String>,
    onBookmarkClick: (String) -> Unit,
    onItemClick: (Earthquake) -> Unit
) {
    if (earthquakeList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Nessun terremoto salvato")
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Usiamo 'index' per accedere alla lista in modo sicuro
        items(count = earthquakeList.size) { index ->
            val earthquake = earthquakeList[index]
            val stringId = earthquake.eventId.toString()

            ListItem(
                place = earthquake.place,
                magnitude = earthquake.magnitude,
                depth = earthquake.depth,
                date = earthquake.getFormattedTime(),
                isBookmarked = bookmarkIds.contains(stringId),
                onBookmarkClick = { onBookmarkClick(stringId) },
                onItemClick = { onItemClick(earthquake) }
            )
        }
    }
}

@Composable
private fun ListItem(
    place: String,
    magnitude: Double,
    depth: Double?,
    date: String,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onItemClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onItemClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = place, style = typography.titleMedium)
            Text(text = "Magnitudo: $magnitude Ml", style = typography.titleSmall)
            Text(text = "Profondità: ${depth ?: "Sconosciuta"} Km", style = typography.titleSmall)
            Text(text = date, style = typography.labelSmall)

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onBookmarkClick) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Rimuovi",
                        tint = if (isBookmarked) Color.Black else Color.Gray
                    )
                }
                TextButton(onClick = { /* Condividi */ }) {
                    Icon(imageVector = Icons.Default.IosShare, contentDescription = "Condividi", tint = Color.Black)
                }
            }
        }
    }
}