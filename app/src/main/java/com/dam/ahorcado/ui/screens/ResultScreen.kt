package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.data.PlayedWord
import com.dam.ahorcado.ui.navigation.shareScore
import com.dam.ahorcado.viewmodel.GameViewModel
import com.example.ahorcado.ui.theme.ElAhorcadoTheme
import com.example.elahorcado.R

// ---------- PANTALLA: obtiene el estado y lanza el Intent ----------
@Composable
fun ResultScreen(
    jugador: String,
    puntuacion: Int,
    gameViewModel: GameViewModel,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by gameViewModel.uiState.collectAsState()
    val context = LocalContext.current

    // los textos se resuelven aquí, fuera del onClick
    val subject = stringResource(R.string.share_subject)
    val summary = stringResource(
        R.string.share_text,
        jugador,
        puntuacion,
        uiState.playedWords.count { it.guessed },
        uiState.playedWords.size
    )

    ResultContent(
        jugador = jugador,
        puntuacion = puntuacion,
        playedWords = uiState.playedWords,
        onShare = { shareScore(context, subject, summary) },  // Intent ACTION_SEND
        onPlayAgain = onPlayAgain,
        modifier = modifier
    )
}

// ---------- CONTENIDO: solo pinta ----------
@Composable
fun ResultContent(
    jugador: String,
    puntuacion: Int,
    playedWords: List<PlayedWord>,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.result_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.final_score, jugador, puntuacion),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.played_words),
            style = MaterialTheme.typography.titleMedium
        )

        // Resumen de palabras en LazyColumn (ocupa el espacio que sobra)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(playedWords) { played ->
                PlayedWordItem(played)
            }
        }

        Button(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.share_score))
        }
        OutlinedButton(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.play_again))
        }
    }
}

// ---------- AUXILIAR: una fila del resumen ----------
@Composable
fun PlayedWordItem(played: PlayedWord, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(played.word.uppercase(), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(if (played.guessed) R.string.guessed else R.string.failed),
                color = if (played.guessed) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}

// ---------- PREVIEWS ----------
private val previewWords = listOf(
    PlayedWord("catan", true),
    PlayedWord("risk", false),
    PlayedWord("ajedrez", true)
)

@Preview(showBackground = true)
@Composable
fun ResultContentPreview() {
    ElAhorcadoTheme {
        ResultContent("Belén", 95, previewWords, {}, {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ResultContentDarkPreview() {
    ElAhorcadoTheme(darkTheme = true) {
        ResultContent("Belén", 95, previewWords, {}, {})
    }
}