package com.example.pedir.data.repository

import com.example.pedir.data.api.RetrofitClient
import com.example.pedir.data.model.Pedido
import com.example.pedir.data.model.PedidoRequest
import com.example.pedir.data.model.PedidoResponse
import com.example.pedir.data.model.Producto
import com.example.pedir.data.model.ProductoDetalle

class PedidoRepository {

    private val api = RetrofitClient.apiService

    suspend fun obtenerCategorias(): Result<List<String>> {
        return try {
            val response = api.obtenerCategorias()
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.categorias) }
                    ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerProductos(categoria: String? = null): Result<List<Producto>> {
        return try {
            val response = api.obtenerProductos(categoria)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.productos) }
                    ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerProductoDetalle(id: Int): Result<ProductoDetalle> {
        return try {
            val response = api.obtenerProductoDetalle(id)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearPedido(request: PedidoRequest): Result<PedidoResponse> {
        return try {
            val response = api.crearPedido(request)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerPedidos(): Result<List<Pedido>> {
        return try {
            val response = api.obtenerPedidos()
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it.pedidos) }
                    ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
