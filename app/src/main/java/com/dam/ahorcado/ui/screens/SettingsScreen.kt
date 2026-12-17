package com.dam.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.viewmodel.SettingsUiState
import com.dam.ahorcado.viewmodel.SettingsViewModel
import com.example.ahorcado.ui.theme.ElAhorcadoTheme
import com.example.elahorcado.R

// ---------- PANTALLA: obtiene el estado y llama al ViewModel ----------
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by settingsViewModel.uiState.collectAsState()

    SettingsContent(
        settings = settings,
        onDarkThemeChange = settingsViewModel::setDarkTheme,
        onWordsPerGameChange = settingsViewModel::setWordsPerGame,
        onHintsChange = settingsViewModel::setHintsEnabled,
        onShowCategoryChange = settingsViewModel::setShowCategory,
        modifier = modifier
    )
}

// ---------- CONTENIDO: solo pinta ----------
@Composable
fun SettingsContent(
    settings: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsPerGameChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    onShowCategoryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SwitchSetting(
            label = stringResource(R.string.dark_theme),
            checked = settings.darkTheme,
            onCheckedChange = onDarkThemeChange
        )

        WordsPerGameSetting(
            selected = settings.wordsPerGame,
            onSelected = onWordsPerGameChange
        )

        SwitchSetting(
            label = stringResource(R.string.enable_hints),
            checked = settings.hintsEnabled,
            onCheckedChange = onHintsChange
        )

        CheckboxSetting(
            label = stringResource(R.string.show_category),
            checked = settings.showCategory,
            onCheckedChange = onShowCategoryChange
        )
    }
}

// ---------- AUXILIARES (estado y eventos por parámetro) ----------
@Composable
fun SwitchSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label)
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
fun WordsPerGameSetting(
    selected: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.words_per_game),
                style = MaterialTheme.typography.titleMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf(5, 10).forEach { option ->
                    RadioButton(selected = selected == option, onClick = { onSelected(option) })
                    Text(option.toString())
                }
            }
        }
    }
}

@Composable
fun CheckboxSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
            Text(label)
        }
    }
}

// ---------- PREVIEWS ----------
@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    ElAhorcadoTheme {
        SettingsContent(SettingsUiState(), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsContentDarkPreview() {
    ElAhorcadoTheme(darkTheme = true) {
        SettingsContent(SettingsUiState(darkTheme = true), {}, {}, {}, {})
    }
}