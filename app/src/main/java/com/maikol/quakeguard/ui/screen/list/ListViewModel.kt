package com.maikol.quakeguard.ui.screen.list

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.usecase.GetEarthquakesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import com.maikol.quakeguard.domain.repositories.LocalRepository
import com.maikol.quakeguard.domain.usecase.ToggleBookmarkUseCase


data class ListUiState(
    val items: List<Earthquake> = emptyList(),
    val bookmarkIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val minMagnitude: Int = 0, //magnitudo minima
    val userMessage: String? = null
)

@HiltViewModel //per injection di istanze
class ListViewModel @Inject constructor(
    private val getEarthquakesUseCase: GetEarthquakesUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val bookmarksRepository: BookmarksRepository,
    private val localRepository: LocalRepository
) : ViewModel() {

    var uiState  by mutableStateOf(ListUiState())
        private set

    init{
        viewModelScope.launch {
            bookmarksRepository.getBookmarksIds().collect { ids ->
                uiState = uiState.copy(bookmarkIds = ids)
            }
        }
        load(minMagnitude = 0)
    }

    //gestione dei bookmarks
    fun toggleBookmark(id: String) {
        viewModelScope.launch {
            // 1. Cerchiamo il terremoto nella lista che stiamo visualizzando
            val quake = uiState.items.find { it.eventId.toString() == id }

            // 2. Se lo stiamo salvando (e non rimuovendo), lo mettiamo nel DB come bookmark
            if (!uiState.bookmarkIds.contains(id)) {
                quake?.let { localRepository.saveAsBookmark(it) }
            }

            // 3. Chiamiamo lo use case per aggiornare il DataStore (la memoria del device)
            toggleBookmarkUseCase(id)
        }
    }
    // Per resettare il messaggio dopo che è stato mostrato
    fun dismissMessage() {
        uiState = uiState.copy(userMessage = null)
    }

    //aggiorno la magnitudo minima
    fun updateMinMagnitude(newMag: Int) {
        uiState = uiState.copy(minMagnitude = newMag)
        load(newMag) // Ricarichiamo i dati applicando il nuovo filtro
    }

    fun refresh() {
        load(uiState.minMagnitude)
    }

    private fun load(minMagnitude: Int){//li deve caricare sia da db che da remoto
        viewModelScope.launch { //nel data layer gli ho detto di andare sulla coroutine di i/o
            getEarthquakesUseCase(minMagnitude).collect {
                uiState = when(it) {
                    is Result.Loading -> uiState.copy(isLoading = true)
                    is Result.Success -> uiState.copy(items = it.data, isLoading = false)
                    is Result.Error -> uiState.copy(error = it.message, isLoading = false)
                }
            }
        }

    }

}