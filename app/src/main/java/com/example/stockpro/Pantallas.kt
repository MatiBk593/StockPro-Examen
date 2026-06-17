package com.example.stockpro

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// ==========================================
// PANTALLA 1: INGRESO
// ==========================================
@Composable
fun PantallaIngreso(navController: NavController) {
    var nombre by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Bienvenido a StockPro",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del operario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.navigate("catalogo/$nombre") },
            enabled = nombre.length >= 3,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar al Sistema")
        }
    }
}
// ==========================================
// PANTALLA 2: CATÁLOGO DE INVENTARIO
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(navController: NavController, viewModel: StockViewModel, operario: String) {
    var verSoloCritico by remember { mutableStateOf(false) }

    val listaMostrar = if (verSoloCritico) {
        viewModel.obtenerProductosEnRiesgo()
    } else {
        viewModel.productos
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("reporte") }) {
                Text("Reporte", modifier = Modifier.padding(8.dp))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Operario: $operario",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(
                    onClick = { verSoloCritico = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!verSoloCritico) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                ) {
                    Text("Ver Todo")
                }
                Button(
                    onClick = { verSoloCritico = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (verSoloCritico) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                ) {
                    Text("Stock Crítico")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(listaMostrar) { producto ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { navController.navigate("edicion/${producto.id}") },
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = producto.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(text = "Precio: $${producto.precio}")
                            Text(
                                text = "Stock: ${producto.stockActual}",
                                color = if (producto.stockActual < 5) Color.Red else Color.Black,
                                fontWeight = if (producto.stockActual < 5) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}
// ==========================================
// PANTALLA 3: EDICIÓN DE STOCK
// ==========================================
@Composable
fun PantallaEdicion(navController: NavController, viewModel: StockViewModel, id: Int) {
    val producto = viewModel.obtenerProducto(id)

    if (producto != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = producto.nombre, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text(text = producto.descripcion, fontSize = 18.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(32.dp))
            Text(text = "Stock Actual", fontSize = 20.sp)
            Text(text = "${producto.stockActual}", fontSize = 64.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    enabled = producto.stockActual > 0,
                    onClick = { viewModel.actualizarStock(id, producto.stockActual - 1) },
                    modifier = Modifier.size(80.dp)
                ) {
                    Text("-1", fontSize = 24.sp)
                }
                Button(
                    onClick = { viewModel.actualizarStock(id, producto.stockActual + 1) },
                    modifier = Modifier.size(80.dp)
                ) {
                    Text("+1", fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar y Volver")
            }
        }
    }
}
// ==========================================
// PANTALLA 4: REPORTE FINANCIERO
// ==========================================
@Composable
fun PantallaReporte(navController: NavController, viewModel: StockViewModel) {
    val capitalTotal = viewModel.calcularValorTotalInventario()
    val productosEnCero = viewModel.obtenerTotalProductosStockCero()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Capital Invertido Total", fontSize = 20.sp)
                Text(
                    text = "$${String.format("%.2f", capitalTotal)}",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Total de productos con stock en cero:", fontSize = 18.sp)
                Text(
                    text = "$productosEnCero",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (productosEnCero > 0) Color.Red else Color.Black
                )
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al Catálogo")
        }
    }
}