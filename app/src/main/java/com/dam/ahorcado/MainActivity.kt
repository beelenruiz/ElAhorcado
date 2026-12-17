package com.dam.ahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import com.dam.ahorcado.ui.navigation.AppNavHost
import com.dam.ahorcado.viewmodel.SettingsViewModel
import com.example.ahorcado.ui.theme.ElAhorcadoTheme

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.uiState.collectAsState()
            ElAhorcadoTheme(darkTheme = settings.darkTheme) {
                AppNavHost(settingsViewModel)
            }
        }
    }
}