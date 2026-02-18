package com.maikol.quakeguard.ui.screen.bookmarks


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.domain.usecase.GetBookmarksUseCase
import com.maikol.quakeguard.domain.usecase.ToggleBookmarkUseCase
import com.maikol.quakeguard.ui.screen.list.ListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val getBookmarksUseCase: GetBookmarksUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase
) : ViewModel() {

    // Usiamo lo stato comune della lista
    var uiState by mutableStateOf(ListUiState())
        private set

    init {
        loadBookmarks()
    }

    private fun loadBookmarks() {
        viewModelScope.launch {
            getBookmarksUseCase().collect { result ->
                uiState = when (result) {
                    is Result.Loading -> uiState.copy(isLoading = true)
                    is Result.Success -> uiState.copy(
                        items = result.data ?: emptyList(),
                        isLoading = false,
                        // In questa schermata, tutti gli items sono bookmark
                        bookmarkIds = result.data?.map { it.eventId.toString() }?.toSet() ?: emptySet()
                    )
                    is Result.Error -> uiState.copy(error = result.message, isLoading = false)
                }
            }
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            toggleBookmarkUseCase(id)
        }
    }
}