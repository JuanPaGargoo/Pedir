package com.example.pedir.data.api

import com.example.pedir.data.model.CategoriasResponse
import com.example.pedir.data.model.Pedido
import com.example.pedir.data.model.PedidoRequest
import com.example.pedir.data.model.PedidoResponse
import com.example.pedir.data.model.PedidosResponse
import com.example.pedir.data.model.ProductoDetalle
import com.example.pedir.data.model.ProductosResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PedirApiService {

    @GET("api/ping")
    suspend fun ping(): Response<Map<String, String>>

    @GET("api/categorias")
    suspend fun obtenerCategorias(): Response<CategoriasResponse>

    @GET("api/productos")
    suspend fun obtenerProductos(@Query("categoria") categoria: String? = null): Response<ProductosResponse>

    @GET("api/productos/{id}")
    suspend fun obtenerProductoDetalle(@Path("id") id: Int): Response<ProductoDetalle>

    @POST("api/pedidos")
    suspend fun crearPedido(@Body request: PedidoRequest): Response<PedidoResponse>

    @GET("api/pedidos")
    suspend fun obtenerPedidos(): Response<PedidosResponse>

    @GET("api/pedidos/{id}")
    suspend fun obtenerPedidoDetalle(@Path("id") id: Int): Response<Pedido>
}
