package com.maikol.quakeguard.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {
    // Stato semplice per la magnitudo
    var uiState by mutableStateOf(MainUiState())
        private set

    fun updateMinMagnitude(value: Int) {
        uiState = uiState.copy(minMagnitude = value)
    }
}

data class MainUiState(
    val minMagnitude: Int = 0
)