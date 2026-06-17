package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AddEditScreen
import com.example.ui.CalendarScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PlantaoViewModel

/**
 * Atividade Principal do aplicativo "Plantão Fácil".
 * Define o fluxo de navegação do app usando Jetpack Navigation Compose e centraliza o ViewModel.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Instaciação do ViewModel de forma isolada e testável com o Factory customizado
        val viewModel = ViewModelProvider(
            this,
            PlantaoViewModel.Factory(applicationContext)
        )[PlantaoViewModel::class.java]

        setContent {
            MyApplicationTheme {
                // Controlador de Navegação Jetpack Compose
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "calendar",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // Rota 1: Calendário mensal de plantões
                        composable("calendar") {
                            CalendarScreen(
                                viewModel = viewModel,
                                onNavigateToAddPlantao = { dateStr ->
                                    navController.navigate("add_edit?dateStr=$dateStr&plantaoId=-1")
                                },
                                onNavigateToEditPlantao = { id, dateStr ->
                                    navController.navigate("add_edit?dateStr=$dateStr&plantaoId=$id")
                                }
                            )
                        }

                        // Rota 2: Formulário de Adicionar ou Editar plantão
                        composable(
                            route = "add_edit?dateStr={dateStr}&plantaoId={plantaoId}",
                            arguments = listOf(
                                navArgument("dateStr") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                },
                                navArgument("plantaoId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                }
                            )
                        ) { backStackEntry ->
                            val dateStr = backStackEntry.arguments?.getString("dateStr") ?: ""
                            val plantaoId = backStackEntry.arguments?.getLong("plantaoId") ?: -1L

                            AddEditScreen(
                                viewModel = viewModel,
                                dateStr = dateStr,
                                plantaoId = plantaoId,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

