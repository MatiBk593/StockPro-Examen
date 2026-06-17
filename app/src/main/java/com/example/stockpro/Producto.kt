package com.example.stockpro
// Esta es la data class que te pide el examen con los 5 campos exactos.
data class Producto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    var stockActual: Int
)