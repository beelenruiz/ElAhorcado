package com.dam.ahorcado.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dam.ahorcado.data.model.Category
import com.dam.ahorcado.ui.screens.GameScreen
import com.dam.ahorcado.ui.screens.HomeScreen
import com.dam.ahorcado.ui.screens.ResultScreen
import com.dam.ahorcado.ui.screens.SettingsScreen
import com.dam.ahorcado.viewmodel.GameViewModel
import com.dam.ahorcado.viewmodel.SettingsViewModel
import com.example.elahorcado.R


// rutas con argumentos (las del PDF)
private val GAME_ROUTE = "${AhorcadoScreen.Game.route}/{jugador}/{categoria}/{dificultad}"
private val RESULT_ROUTE = "${AhorcadoScreen.Result.route}/{jugador}/{puntuacion}"

// topBar -----------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhorcadoAppBar(
    title: String,
    showAbandon: Boolean,
    onAbandonClick: () -> Unit
) {
    TopAppBar(
        title = { Text(title) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        actions = {
            if (showAbandon) {
                TextButton(
                    onClick = onAbandonClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(stringResource(R.string.abandon))
                }
            }
        }
    )
}

// navHost ----------------------------------------------------------------
@Composable
fun AppNavHost(
    settingsViewModel: SettingsViewModel,
    viewModel: GameViewModel = viewModel(),   // compartido por Juego y Resultado
    navController: NavHostController = rememberNavController()
) {
    val settings by settingsViewModel.uiState.collectAsState()

    // en qué pantalla estamos
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val inGame = currentRoute.startsWith(AhorcadoScreen.Game.route)
    val inSettings = currentRoute == AhorcadoScreen.Settings.route

    val titleRes = when {
        inGame -> AhorcadoScreen.Game.title
        currentRoute.startsWith(AhorcadoScreen.Result.route) -> AhorcadoScreen.Result.title
        inSettings -> AhorcadoScreen.Settings.title
        else -> AhorcadoScreen.Start.title
    }

    // diálogo de abandonar partida
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text(stringResource(R.string.abandon_title)) },
            text = { Text(stringResource(R.string.abandon_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showAbandonDialog = false
                    navController.popBackStack(AhorcadoScreen.Start.route, inclusive = false)
                }) { Text(stringResource(R.string.yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            AhorcadoAppBar(
                title = stringResource(titleRes),
                showAbandon = inGame,
                onAbandonClick = { showAbandonDialog = true }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !inSettings,
                    onClick = {
                        navController.popBackStack(AhorcadoScreen.Start.route, inclusive = false)
                    },
                    icon = { Text("🎮") },
                    label = { Text(stringResource(R.string.play)) }
                )
                NavigationBarItem(
                    selected = inSettings,
                    onClick = {
                        navController.navigate(AhorcadoScreen.Settings.route) { launchSingleTop = true }
                    },
                    icon = { Text("⚙️") },
                    label = { Text(stringResource(R.string.settings)) }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = AhorcadoScreen.Start.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AhorcadoScreen.Start.route) {
                HomeScreen(
                    onPlay = { jugador, categoria, dificultad ->
                        viewModel.startGame(categoria, dificultad, settings.wordsPerGame)
                        navController.navigate(
                            "${AhorcadoScreen.Game.route}/${Uri.encode(jugador)}/${categoria.name}/${dificultad.name}"
                        )
                    }
                )
            }

            composable(
                route = GAME_ROUTE,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("categoria") { type = NavType.StringType },
                    navArgument("dificultad") { type = NavType.StringType }
                )
            ) { entry ->
                val jugador = entry.arguments?.getString("jugador").orEmpty()
                val categoria = Category.valueOf(entry.arguments?.getString("categoria").orEmpty())

                GameScreen(
                    jugador = jugador,
                    category = categoria,
                    hintsEnabled = settings.hintsEnabled,
                    showCategory = settings.showCategory,
                    gameViewModel = viewModel,
                    onGameOver = { score ->
                        navController.navigate(
                            "${AhorcadoScreen.Result.route}/${Uri.encode(jugador)}/$score"
                        ) {
                            popUpTo(AhorcadoScreen.Start.route)
                        }
                    }
                )
            }

            composable(
                route = RESULT_ROUTE,
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("puntuacion") { type = NavType.IntType }
                )
            ) { entry ->
                val jugador = entry.arguments?.getString("jugador").orEmpty()
                val puntuacion = entry.arguments?.getInt("puntuacion") ?: 0
                ResultScreen(
                    jugador = jugador,
                    puntuacion = puntuacion,
                    gameViewModel = viewModel,
                    onPlayAgain = {
                        navController.popBackStack(AhorcadoScreen.Start.route, inclusive = false)
                    }
                )
            }

            composable(route = AhorcadoScreen.Settings.route) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }
    }
}

// opcion de compartir resultados -----------------------------------------
fun shareScore(
    context: Context, subject: String, summary: String
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    context.startActivity(
        Intent.createChooser(
            intent,
            context.getString(R.string.share_score)
        )
    )
}