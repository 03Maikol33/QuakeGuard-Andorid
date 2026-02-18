package com.maikol.quakeguard.ui.screen.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.maikol.quakeguard.common.getFormattedTime
import com.maikol.quakeguard.domain.model.Earthquake
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenSearch(
    viewModel: SearchViewModel = hiltViewModel(),
    onItemClick: (Earthquake) -> Unit = {}
) {
    val uiState = viewModel.uiState
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Cerca Terremoti",
            style = typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )

        // CARD DEI FILTRI
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // RIGA DATE
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Data Inizio
                    OutlinedTextField(
                        value = uiState.startDate?.let { getFormattedDate(it) } ?: "Dal...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Data Inizio") },
                        modifier = Modifier.weight(1f).clickable { showStartPicker = true },
                        enabled = false, // Disabilitiamo l'input manuale per forzare il picker
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    // Data Fine
                    OutlinedTextField(
                        value = uiState.endDate?.let { getFormattedDate(it) } ?: "Al...",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Data Fine") },
                        modifier = Modifier.weight(1f).clickable { showEndPicker = true },
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                // RIGA MAGNITUDO
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.minMag,
                        onValueChange = { viewModel.onMinMagChange(it) },
                        label = { Text("Mag Min") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = uiState.maxMag,
                        onValueChange = { viewModel.onMaxMagChange(it) },
                        label = { Text("Mag Max") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }

                // TASTO CERCA
                Button(
                    onClick = { viewModel.search() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, Color.Black),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Black)
                ) {
                    if (uiState.isLoading) {
                        // CORREZIONE: Usa Modifier per la dimensione
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.Black
                        )
                    } else {
                        Text("CERCA")
                    }
                }
            }
        }

        // RISULTATI
        ListContent(
            items = uiState.items,
            bookmarkIds = uiState.bookmarkIds,
            onBookmarkClick = { id -> viewModel.toggleBookmark(id) },
            onItemClick = onItemClick,
            modifier = Modifier.weight(1f)
        )
    }

    // DIALOGS PER DATE PICKER
    if (showStartPicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onStartDateChange(datePickerState.selectedDateMillis)
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showEndPicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onEndDateChange(datePickerState.selectedDateMillis)
                    showEndPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun ListContent(
    items: List<Earthquake>,
    bookmarkIds: Set<String>,
    onBookmarkClick: (String) -> Unit,
    onItemClick: (Earthquake) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Nessun terremoto trovato", style = typography.bodyMedium)
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(count = items.size) { index ->
                val quake = items[index]
                val idStr = quake.eventId.toString()

                ListItem(
                    place = quake.place,
                    magnitude = quake.magnitude,
                    depth = quake.depth,
                    date = quake.getFormattedTime(),
                    isBookmarked = bookmarkIds.contains(idStr),
                    onBookmarkClick = { onBookmarkClick(idStr) }, // Chiusa correttamente la graffa
                    onItemClick = { onItemClick(quake) }
                )
            }
        }
    }
}

@Composable
private fun ListItem(
    place: String,
    magnitude: Double,
    depth: Double?,
    date: String,
    isBookmarked: Boolean = false,
    onBookmarkClick: () -> Unit = {},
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onBookmarkClick) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Salva",
                        tint = Color.Black,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
                TextButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.IosShare,
                        contentDescription = "Condividi",
                        tint = Color.Black,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }
    }
}

fun getFormattedDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

