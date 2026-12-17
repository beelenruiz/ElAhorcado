package com.dam.ahorcado.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.data.model.Difficulty
import com.example.ahorcado.ui.theme.ElAhorcadoTheme
import com.example.elahorcado.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPlay: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable: no se pierde al rotar la pantalla
    var name by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf(Category.entries.first()) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Nombre del jugador, con validación de campo vacío
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                showError = false
            },
            label = { Text(stringResource(R.string.player_name)) },
            isError = showError,
            supportingText = {
                if (showError) Text(stringResource(R.string.name_required))
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Categoría con RadioButton
        Text(
            text = stringResource(R.string.category),
            style = MaterialTheme.typography.titleMedium
        )
        Category.entries.forEach { c ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = category == c, onClick = { category = c })
                Text(stringResource(c.nameRes))
            }
        }

        // Dificultad con ExposedDropdownMenuBox
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = stringResource(difficulty.nameRes),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.difficulty)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                Difficulty.entries.forEach { d ->
                    DropdownMenuItem(
                        text = { Text(stringResource(d.nameRes)) },
                        onClick = {
                            difficulty = d
                            expanded = false
                        }
                    )
                }
            }
        }

        // Botón Jugar
        Button(
            onClick = {
                if (name.isBlank()) showError = true
                else onPlay(name.trim(), category, difficulty)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.play))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ElAhorcadoTheme {
        HomeScreen(onPlay = { _, _, _ -> })
    }
}