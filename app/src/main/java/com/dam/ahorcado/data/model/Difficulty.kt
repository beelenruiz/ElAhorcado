package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.example.elahorcado.R

enum class Difficulty(@StringRes val nameRes: Int, val maxAttempsts: Int) {
    FACIL(R.string.diff_facil, 8),
    NORMAL(R.string.diff_normal, 6),
    DIFICIL(R.string.diff_dificil, 4)
}