package com.dam.ahorcado.data

import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty

// palabras ya jugadas y el resultado
data class PlayedWord(val word: String, val guessed: Boolean)

data class GameUiState(
    val hiddenWord: String = "",
    val usedLetters: Set<Char> = emptySet(),
    val mistakes: Int = 0,
    val maxAttempts: Int = 6,
    val score: Int = 0,
    val wordCount: Int = 1,
    val totalWords: Int = DEFAULT_WORDS_PER_GAME,
    val isLetterRepeated: Boolean = false,
    val currentWordResult: PlayedWord? = null,
    val playedWords: List<PlayedWord> = emptyList(),
    val isGameOver: Boolean = false,
    val category: Category = Category.JUEGOSMESA,
    val difficulty: Difficulty = Difficulty.NORMAL,
) {
    val attemptsLeft get() = maxAttempts - mistakes
}