package com.example.pedir.data.model

data class PedidoRequest(
    val total: Double,
    val nombre_cliente: String,
    val telefono: String,
    val items: List<PedidoItemRequest>
)
