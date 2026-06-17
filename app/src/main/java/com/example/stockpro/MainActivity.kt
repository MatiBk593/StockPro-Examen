package com.example.stockpro // NO BORRES TU PACKAGE ORIGINAL

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Fondo por defecto de la aplicación
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                // 1. Instanciamos el único ViewModel que se compartirá
                val viewModel: StockViewModel = viewModel()
                // 2. Creamos el controlador de navegación
                val navController = rememberNavController()

                // 3. Configuramos el NavHost con las 4 rutas
                NavHost(navController = navController, startDestination = "ingreso") {

                    // Ruta 1: Pantalla de Ingreso
                    composable("ingreso") {
                        PantallaIngreso(navController)
                    }

                    // Ruta 2: Catálogo (Recibe el nombre del operario como parámetro)
                    composable("catalogo/{operario}") { backStackEntry ->
                        val operario = backStackEntry.arguments?.getString("operario") ?: ""
                        PantallaCatalogo(navController, viewModel, operario)
                    }

                    // Ruta 3: Edición de Stock (Recibe el ID del producto)
                    composable("edicion/{id}") { backStackEntry ->
                        val idString = backStackEntry.arguments?.getString("id") ?: "0"
                        val id = idString.toIntOrNull() ?: 0
                        PantallaEdicion(navController, viewModel, id)
                    }

                    // Ruta 4: Reporte Financiero
                    composable("reporte") {
                        PantallaReporte(navController, viewModel)
                    }
                }
            }
        }
    }
}