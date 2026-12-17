package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dam.ahorcado.data.GameUiState
import com.dam.ahorcado.data.PlayedWord
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.viewmodel.GameViewModel
import com.example.ahorcado.ui.theme.ElAhorcadoTheme
import com.example.elahorcado.R

// ---------- PANTALLA: obtiene el estado y conecta eventos con el ViewModel ----------
@Composable
fun GameScreen(
    jugador: String,
    category: Category,
    hintsEnabled: Boolean,
    showCategory: Boolean,
    gameViewModel: GameViewModel,
    onGameOver: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by gameViewModel.uiState.collectAsState()
    var letter by rememberSaveable { mutableStateOf("") }

    // Cuando la partida termina, navega a Resultado con la puntuación
    LaunchedEffect(uiState.isGameOver) {
        if (uiState.isGameOver) onGameOver(uiState.score)
    }

    GameContent(
        uiState = uiState,
        jugador = jugador,
        categoryName = stringResource(category.nameRes),
        hintsEnabled = hintsEnabled,
        showCategory = showCategory,
        letter = letter,
        onLetterChange = { letter = it.takeLast(1) },
        onTryLetter = {
            gameViewModel.guessLetter(letter)
            letter = ""
        },
        onHint = gameViewModel::useHint,
        onNextWord = gameViewModel::nextWord,
        modifier = modifier
    )
}

// ---------- CONTENIDO: solo pinta, no conoce el ViewModel ----------
@Composable
fun GameContent(
    uiState: GameUiState,
    jugador: String,
    categoryName: String,
    hintsEnabled: Boolean,
    showCategory: Boolean,
    letter: String,
    onLetterChange: (String) -> Unit,
    onTryLetter: () -> Unit,
    onHint: () -> Unit,
    onNextWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result = uiState.currentWordResult

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // que también quepa en horizontal
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GameStatus(
            jugador = jugador,
            wordCount = uiState.wordCount,
            totalWords = uiState.totalWords,
            score = uiState.score
        )

        if (showCategory) {
            CategoryChip(categoryName)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HangmanImage(mistakes = uiState.mistakes, maxAttempts = uiState.maxAttempts)
                HiddenWord(uiState.hiddenWord)
            }
        }

        AttemptsIndicator(attemptsLeft = uiState.attemptsLeft, maxAttempts = uiState.maxAttempts)

        if (result == null) {
            LetterInput(
                letter = letter,
                onLetterChange = onLetterChange,
                isError = uiState.isLetterRepeated,
                onTryLetter = onTryLetter
            )
            if (hintsEnabled) {
                OutlinedButton(
                    onClick = onHint,
                    enabled = uiState.attemptsLeft > 1  // la pista resta un intento
                ) { Text(stringResource(R.string.hint)) }
            }
        } else {
            WordResult(
                result = result,
                isLastWord = uiState.wordCount >= uiState.totalWords,
                onNextWord = onNextWord
            )
        }

        UsedLetters(uiState.usedLetters)
    }
}

// nombre del jugador, palabra y puntuación ------------------------------------------------
@Composable
fun GameStatus(jugador: String, wordCount: Int, totalWords: Int, score: Int) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.player_label, jugador), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.word_count, wordCount, totalWords))
            Text(stringResource(R.string.score, score))
        }
    }
}

// muestra la categoria activa ----------------------------------------------------------
@Composable
fun CategoryChip(name: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = stringResource(R.string.category_label, name),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

// imagen del ahorcado -------------------------------------------------------------------
private val hangmanImages = listOf(
    R.drawable.ahorcado_0, R.drawable.ahorcado_1, R.drawable.ahorcado_2,
    R.drawable.ahorcado_3, R.drawable.ahorcado_4, R.drawable.ahorcado_5,
    R.drawable.ahorcado_6, R.drawable.ahorcado_7, R.drawable.ahorcado_8
)

@Composable
fun HangmanImage(mistakes: Int, maxAttempts: Int, modifier: Modifier = Modifier) {
    // 9 imágenes (0..8): el último fallo siempre llega a la imagen 8
    val last = hangmanImages.lastIndex
    val index = (mistakes * last / maxAttempts).coerceIn(0, last)
    Image(
        painter = painterResource(hangmanImages[index]),
        contentDescription = stringResource(R.string.hangman_desc),
        modifier = modifier.height(180.dp)
    )
}

// palabra oculta --------------------------------------------------------------------
@Composable
fun HiddenWord(word: String, modifier: Modifier = Modifier) {
    Text(
        text = word,
        fontSize = 30.sp,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

// numero de intentos y barra de progreso ------------------------------------------------------
@Composable
fun AttemptsIndicator(attemptsLeft: Int, maxAttempts: Int, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.attempts_left, attemptsLeft))
        LinearProgressIndicator(
            progress = { attemptsLeft.toFloat() / maxAttempts },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// cuadro de texto para introducir la palabra ---------------------------------------------------
@Composable
fun LetterInput(
    letter: String,
    onLetterChange: (String) -> Unit,
    isError: Boolean,
    onTryLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = letter,
            onValueChange = onLetterChange,
            label = { Text(stringResource(R.string.letter)) },
            singleLine = true,
            isError = isError,
            supportingText = { if (isError) Text(stringResource(R.string.letter_repeated)) },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (letter.isNotBlank()) onTryLetter() }),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onTryLetter,
            enabled = letter.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.try_letter)) }
    }
}

@Composable
fun WordResult(result: PlayedWord, isLastWord: Boolean, onNextWord: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(if (result.guessed) R.string.word_guessed else R.string.word_lost),
            style = MaterialTheme.typography.titleLarge
        )
        Button(onClick = onNextWord) {
            Text(stringResource(if (isLastWord) R.string.see_result else R.string.next_word))
        }
    }
}

// letras usadas ----------------------------------------------------------------
@Composable
fun UsedLetters(letters: Set<Char>, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.used_letters, letters.joinToString(" ").uppercase()),
        modifier = modifier
    )
}

// ---------- PREVIEWS ----------
private val previewState = GameUiState(
    hiddenWord = "C A _ _ N",
    usedLetters = setOf('c', 'a', 'n', 'z'),
    mistakes = 1,
    score = 25
)

@Preview(showBackground = true)
@Composable
fun GameContentPreview() {
    ElAhorcadoTheme {
        GameContent(previewState, "Belén", "Juegos de mesa", true, true, "", {}, {}, {}, {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GameContentDarkPreview() {
    ElAhorcadoTheme(darkTheme = true) {
        GameContent(previewState, "Belén", "Juegos de mesa", true, true, "", {}, {}, {}, {})
    }
}