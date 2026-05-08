package com.example.pedir.data.model

data class Pedido(
    val id: Int,
    val fecha: String,
    val total: Double,
    val estado: String,
    val nombre_cliente: String,
    val telefono: String
)
