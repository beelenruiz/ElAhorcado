package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.DEFAULT_DARK_THEME
import com.dam.ahorcado.data.DEFAULT_HINTS_ENABLED
import com.dam.ahorcado.data.DEFAULT_WORDS_PER_GAME
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val darkTheme: Boolean = DEFAULT_DARK_THEME,
    val wordsPerGame: Int = DEFAULT_WORDS_PER_GAME,
    val hintsEnabled: Boolean = DEFAULT_HINTS_ENABLED,
    val showCategory: Boolean = true
)

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(value: Boolean) = _uiState.update { it.copy(darkTheme = value) }
    fun setWordsPerGame(value: Int) = _uiState.update { it.copy(wordsPerGame = value) }
    fun setHintsEnabled(value: Boolean) = _uiState.update { it.copy(hintsEnabled = value) }
    fun setShowCategory(value: Boolean) = _uiState.update { it.copy(showCategory = value) }
}