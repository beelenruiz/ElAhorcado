package com.dam.ahorcado.data.model

import androidx.annotation.StringRes
import com.example.elahorcado.R

enum class Category(@StringRes val nameRes: Int) {
    MARCAS(R.string.cat_marcas),
    JUEGOSMESA(R.string.cat_juegosMesa),
    PELICULAS(R.string.cat_peliculas)
}