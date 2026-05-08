package com.example.pedir.data.model

data class ProductoDetalle(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val imagen_url: String,
    val descripcion: String,
    val precio_base: Double,
    val activo: Boolean,
    val tamanios: List<Tamanio>,
    val extras: List<Extra>
)
