package com.dam.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.ahorcado.data.BONUS_PER_ATTEMPT
import com.dam.ahorcado.data.GameUiState
import com.dam.ahorcado.data.PlayedWord
import com.dam.ahorcado.data.SCORE_INCREASE
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.dam.ahorcado.data.words.boardGamesWordsData
import com.dam.ahorcado.data.words.brandsWordsData
import com.dam.ahorcado.data.words.filmsWordsData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel: ViewModel() {

    // estado
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private lateinit var currentWord: String
    private var usedWords: MutableSet<String> = mutableSetOf()
    private val allWords = when (_uiState.value.category) {
        Category.MARCAS -> brandsWordsData
        Category.PELICULAS -> filmsWordsData
        Category.JUEGOSMESA -> boardGamesWordsData
    }


    // empezar partida ----------------------------------------------------
    fun startGame(category: Category, difficulty: Difficulty, totalWords: Int) {
        usedWords.clear()
        _uiState.value = GameUiState(
            category = category,
            difficulty = difficulty,
            maxAttempts = difficulty.maxAttempsts,
            totalWords = totalWords
        )
        loadNewWord()
    }


    // elegir palabra -----------------------------------------------------
    private fun pickRandomWord(): String {
        // solo palabras que no se han usado en esta partida
        currentWord = allWords.random()
        if (usedWords.contains(currentWord)) {
            return pickRandomWord()
        } else {
            usedWords.add(currentWord)
            return currentWord
        }
    }

    private fun loadNewWord() {
        pickRandomWord()
        _uiState.update {
            it.copy(
                hiddenWord = hideWord(emptySet()),
                usedLetters = emptySet(),
                mistakes = 0,
                isLetterRepeated = false,
                currentWordResult = null
            )
        }
    }

    // creo la palabra oculta con '_'
    private fun hideWord(used: Set<Char>): String =
        currentWord.map { if (it in used) it else '_' }
            .joinToString(" ")
            .uppercase()


    // probar letra -------------------------------------------------------
    fun guessLetter(input: String) {
        val letter = input.trim().lowercase().firstOrNull() ?: return
        val state = _uiState.value
        if (state.currentWordResult != null) return

        // si la letra ya se habia probado, marco el campo con isError
        if (letter in state.usedLetters) {
            _uiState.update { it.copy(isLetterRepeated = true) }
            return
        }

        // si la letra no esta en la palabra sumo un error
        val mistakes = if (letter in currentWord) state.mistakes else state.mistakes + 1
        applyProgress(state.usedLetters + letter, mistakes)
    }


    // pista -------------------------------------------------------------
    fun useHint() {
        val state = _uiState.value
        if (state.currentWordResult != null) return
        val letter = currentWord.filter { it !in state.usedLetters }.random()
        applyProgress(state.usedLetters + letter, state.mistakes + 1)
    }


    // comprobar ---------------------------------------------------------
    private fun applyProgress(used: Set<Char>, mistakes: Int) {
        val state = _uiState.value
        val won = currentWord.all { it in used }
        // lost true si se agotan los intentos
        val lost = !won && mistakes >= state.maxAttempts
        val attemptsLeft = state.maxAttempts - mistakes
        val result = if (won || lost) PlayedWord(currentWord, won) else null

        _uiState.update {
            it.copy(
                usedLetters = used,
                mistakes = mistakes,
                isLetterRepeated = false,

                // si pierde, se enseña la palabra entera
                hiddenWord = if (lost) currentWord.uppercase().toList().joinToString(" ") else hideWord(used),
                // suma 20 puntos por adivinar y 5 por intento restante
                score = if (won) it.score + SCORE_INCREASE + BONUS_PER_ATTEMPT * attemptsLeft else it.score,
                currentWordResult = result,
                playedWords = if (result != null) it.playedWords + result else it.playedWords
            )
        }
    }


    // siguiente palabra o fin de la partida
    fun nextWord() {
        val state = _uiState.value
        // si las palabras jugadas son las indicadas en GameContants como totales, termina la partida
        if (state.wordCount >= state.totalWords) {
            // la pantalla navega a Resultado
            _uiState.update { it.copy(isGameOver = true) }
        } else {
            _uiState.update { it.copy(wordCount = it.wordCount + 1) }
            loadNewWord()
        }
    }
}