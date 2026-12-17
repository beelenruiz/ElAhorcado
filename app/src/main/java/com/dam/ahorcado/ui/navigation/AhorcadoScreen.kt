package com.dam.ahorcado.ui.navigation

import androidx.annotation.StringRes
import com.example.elahorcado.R

enum class AhorcadoScreen(@StringRes val title: Int, val route: String) {
    Start(R.string.app_name, "inicio"),
    Result(R.string.result, "resultado"),

    // opciones de menu inferior
    Game(R.string.play, "juego"),
    Settings(R.string.settings, "ajustes")
}