package com.example.stockpro

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

class StockViewModel : ViewModel() {

    // 1. Lista reactiva con 6 productos pre-cargados
    private val _productos = mutableStateListOf(
        Producto(1, "Martillo", "Martillo de acero forjado", 15.50, 10),
        Producto(2, "Clavos", "Caja de clavos 2 pulgadas", 5.00, 3), // Stock menor a 5
        Producto(3, "Taladro", "Taladro inalámbrico 20V", 120.00, 0), // Stock en cero
        Producto(4, "Destornillador", "Punta estrella", 4.50, 20),
        Producto(5, "Sierra", "Sierra manual para madera", 18.00, 4), // Stock menor a 5
        Producto(6, "Cinta Métrica", "Cinta de 5 metros", 7.00, 15)
    )

    // Variable pública que las pantallas van a leer
    val productos: List<Producto> get() = _productos

    // 2. Función para obtener un producto por su ID
    fun obtenerProducto(id: Int): Producto? {
        return _productos.find { it.id == id }
    }

    // 3. Función para actualizar el stock desde la Pantalla 3
    fun actualizarStock(id: Int, nuevaCantidad: Int) {
        val index = _productos.indexOfFirst { it.id == id }
        if (index != -1) {
            // Esto le avisa a Compose que la lista cambió para que actualice la pantalla
            _productos[index] = _productos[index].copy(stockActual = nuevaCantidad)
        }
    }

    // 4. Función para la Pantalla 4: Fórmula de sumatoria (Precio * Stock)
    fun calcularValorTotalInventario(): Double {
        return _productos.sumOf { it.precio * it.stockActual }
    }

    // 5. Función para la Pantalla 2: Filtro de stock crítico
    fun obtenerProductosEnRiesgo(): List<Producto> {
        return _productos.filter { it.stockActual < 5 }
    }

    // Función extra para la Pantalla 4: Indicador de productos en cero
    fun obtenerTotalProductosStockCero(): Int {
        return _productos.count { it.stockActual == 0 }
    }
}