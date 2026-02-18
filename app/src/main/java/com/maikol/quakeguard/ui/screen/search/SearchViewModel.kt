package com.maikol.quakeguard.ui.screen.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.usecase.GetEarthquakesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import com.maikol.quakeguard.domain.repositories.LocalRepository
import com.maikol.quakeguard.domain.usecase.SearchEarthquakesUseCase
import com.maikol.quakeguard.domain.usecase.ToggleBookmarkUseCase

data class SearchUiState(
    val items: List<Earthquake> = emptyList(),
    val bookmarkIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    // Parametri di ricerca
    val startDate: Long? = null,
    val endDate: Long? = null,
    val minMag: String = "0.0",
    val maxMag: String = "10.0"
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchEarthquakesUseCase: SearchEarthquakesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val bookmarksRepository: BookmarksRepository,
    private val localRepository: LocalRepository
) : ViewModel() {

    var uiState by mutableStateOf(SearchUiState())
        private set

    init {
        // Osserviamo i segnalibri in tempo reale
        viewModelScope.launch {
            bookmarksRepository.getBookmarksIds().collect { ids ->
                uiState = uiState.copy(bookmarkIds = ids)
            }
        }
    }

    fun toggleBookmark(id: String) {
        viewModelScope.launch {
            val quake = uiState.items.find { it.eventId.toString() == id }

            // Se salviamo un risultato della ricerca, lo forziamo nel DB come bookmark
            if (!uiState.bookmarkIds.contains(id)) {
                quake?.let { localRepository.saveAsBookmark(it) }
            }

            toggleBookmarkUseCase(id)
        }
    }

    fun onStartDateChange(date: Long?) { uiState = uiState.copy(startDate = date) }
    fun onEndDateChange(date: Long?) { uiState = uiState.copy(endDate = date) }
    fun onMinMagChange(mag: String) { uiState = uiState.copy(minMag = mag) }
    fun onMaxMagChange(mag: String) { uiState = uiState.copy(maxMag = mag) }

    fun search() {
        val min = uiState.minMag.toDoubleOrNull() ?: 0.0
        val max = uiState.maxMag.toDoubleOrNull() ?: 10.0

        viewModelScope.launch {
            // Qui chiamerai lo UseCase passando l'intervallo di date e magnitudo
            searchEarthquakesUseCase(
                minMagnitude = min,
                maxMagnitude = max,
                startDate = uiState.startDate,
                endDate = uiState.endDate
            ).collect { result ->
                uiState = when(result) {
                    is Result.Loading -> uiState.copy(isLoading = true)
                    is Result.Success -> uiState.copy(items = result.data, isLoading = false)
                    is Result.Error -> uiState.copy(error = result.message, isLoading = false)
                }
            }
        }
    }
}