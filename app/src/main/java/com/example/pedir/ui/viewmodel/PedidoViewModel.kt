package com.example.pedir.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pedir.data.model.Extra
import com.example.pedir.data.model.Pedido
import com.example.pedir.data.model.PedidoItemRequest
import com.example.pedir.data.model.PedidoRequest
import com.example.pedir.data.model.Producto
import com.example.pedir.data.model.ProductoDetalle
import com.example.pedir.data.model.Tamanio
import com.example.pedir.data.repository.PedidoRepository
import kotlinx.coroutines.launch

class PedidoViewModel : ViewModel() {

    private val repository = PedidoRepository()

    // Wizard state
    var pasoActual by mutableIntStateOf(0)
        private set

    // Catálogo
    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var categorias by mutableStateOf<List<String>>(emptyList())
        private set
    var isLoadingCatalogo by mutableStateOf(false)
        private set

    // Producto seleccionado
    var productoSeleccionado by mutableStateOf<Producto?>(null)
        private set
    var productoDetalle by mutableStateOf<ProductoDetalle?>(null)
        private set
    var isLoadingDetalle by mutableStateOf(false)
        private set

    // Configuración
    var tamanioSeleccionado by mutableStateOf<Tamanio?>(null)
        private set
    val extrasSeleccionados = mutableStateListOf<Extra>()
    var personalizacion by mutableStateOf("")
        private set

    // Precio reactivo
    var precioTotal by mutableDoubleStateOf(0.0)
        private set

    // Cliente
    var nombreCliente by mutableStateOf("")
        private set
    var telefono by mutableStateOf("")
        private set

    // Pedido resultado
    var pedidoCreado by mutableStateOf<com.example.pedir.data.model.PedidoResponse?>(null)
        private set
    var isEnviandoPedido by mutableStateOf(false)
        private set

    // Historial
    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var isLoadingHistorial by mutableStateOf(false)
        private set

    // Errores
    var error by mutableStateOf<String?>(null)
        private set

    init {
        cargarCatalogo()
    }

    fun cargarCatalogo() {
        isLoadingCatalogo = true
        viewModelScope.launch {
            repository.obtenerCategorias()
                .onSuccess { categorias = it }
                .onFailure { /* silencioso */ }

            repository.obtenerProductos()
                .onSuccess { productos = it; isLoadingCatalogo = false }
                .onFailure {
                    isLoadingCatalogo = false
                    error = it.message ?: "Error al cargar productos"
                }
        }
    }

    fun seleccionarProducto(producto: Producto) {
        productoSeleccionado = producto
        productoDetalle = null
        tamanioSeleccionado = null
        extrasSeleccionados.clear()
        personalizacion = ""
        precioTotal = 0.0
        isLoadingDetalle = true
        viewModelScope.launch {
            repository.obtenerProductoDetalle(producto.id)
                .onSuccess { detalle ->
                    productoDetalle = detalle
                    isLoadingDetalle = false
                }
                .onFailure {
                    isLoadingDetalle = false
                    error = it.message ?: "Error al cargar detalle"
                }
        }
    }

    fun seleccionarTamanio(tamanio: Tamanio) {
        tamanioSeleccionado = tamanio
        recalcularPrecio()
    }

    fun toggleExtra(extra: Extra) {
        if (extrasSeleccionados.contains(extra)) {
            extrasSeleccionados.remove(extra)
        } else {
            extrasSeleccionados.add(extra)
        }
        recalcularPrecio()
    }

    fun actualizarPersonalizacion(texto: String) {
        personalizacion = texto
    }

    fun actualizarNombreCliente(nombre: String) {
        nombreCliente = nombre
    }

    fun actualizarTelefono(tel: String) {
        telefono = tel
    }

    private fun recalcularPrecio() {
        val base = productoSeleccionado?.precio_base ?: 0.0
        val mult = tamanioSeleccionado?.multiplicador ?: 1.0
        val extrasTotal = extrasSeleccionados.sumOf { it.precio }
        precioTotal = round((base * mult) + extrasTotal)
    }

    fun avanzarPaso() {
        if (pasoActual < 2) pasoActual++
    }

    fun retrocederPaso() {
        if (pasoActual > 0) pasoActual--
    }

    fun irAlPaso(paso: Int) {
        pasoActual = paso.coerceIn(0, 2)
    }

    fun confirmarPedido() {
        val prod = productoSeleccionado ?: return
        val tam = tamanioSeleccionado ?: return

        isEnviandoPedido = true
        error = null

        val item = PedidoItemRequest(
            producto_id = prod.id,
            tamanio_id = tam.id,
            extras_ids = extrasSeleccionados.map { it.id },
            personalizacion = personalizacion,
            precio_unitario = precioTotal
        )

        val request = PedidoRequest(
            total = precioTotal,
            nombre_cliente = nombreCliente.ifBlank { "Cliente" },
            telefono = telefono.ifBlank { "0000000000" },
            items = listOf(item)
        )

        viewModelScope.launch {
            repository.crearPedido(request)
                .onSuccess { response ->
                    pedidoCreado = response
                    isEnviandoPedido = false
                    cargarHistorial()
                }
                .onFailure {
                    isEnviandoPedido = false
                    error = it.message ?: "Error al crear pedido"
                }
        }
    }

    fun cargarHistorial() {
        isLoadingHistorial = true
        viewModelScope.launch {
            repository.obtenerPedidos()
                .onSuccess { pedidos = it; isLoadingHistorial = false }
                .onFailure { isLoadingHistorial = false }
        }
    }

    fun reiniciarPedido() {
        pasoActual = 0
        productoSeleccionado = null
        productoDetalle = null
        tamanioSeleccionado = null
        extrasSeleccionados.clear()
        personalizacion = ""
        nombreCliente = ""
        telefono = ""
        precioTotal = 0.0
        pedidoCreado = null
        error = null
        cargarCatalogo()
    }

    fun limpiarError() {
        error = null
    }

    fun puedeAvanzar(): Boolean {
        return when (pasoActual) {
            0 -> productoSeleccionado != null
            1 -> tamanioSeleccionado != null
            else -> true
        }
    }
}

private fun round(value: Double): Double {
    return kotlin.math.round(value * 100) / 100
}
