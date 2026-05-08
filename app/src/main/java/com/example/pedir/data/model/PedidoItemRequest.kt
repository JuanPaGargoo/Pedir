package com.example.pedir.data.model

data class PedidoItemRequest(
    val producto_id: Int,
    val tamanio_id: Int,
    val extras_ids: List<Int>,
    val personalizacion: String,
    val precio_unitario: Double
)
