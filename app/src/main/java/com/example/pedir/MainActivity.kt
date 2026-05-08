package com.example.pedir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pedir.ui.HistorialPedidos
import com.example.pedir.ui.Paso1Catalogo
import com.example.pedir.ui.Paso2Configurar
import com.example.pedir.ui.Paso3Resumen
import com.example.pedir.ui.components.WizardProgressBar
import com.example.pedir.ui.theme.PedirTheme
import com.example.pedir.ui.viewmodel.PedidoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PedirTheme {
                PedirApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedirApp(
    viewModel: PedidoViewModel = viewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarHistorial by remember { mutableStateOf(false) }

    val uiState = viewModel

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            uiState.limpiarError()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (mostrarHistorial) "Historial" else "Pedir",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    if (!mostrarHistorial) {
                        IconButton(onClick = { mostrarHistorial = true }) {
                            Icon(Icons.Default.History, contentDescription = "Historial")
                        }
                    }
                },
                navigationIcon = {
                    if (mostrarHistorial) {
                        IconButton(onClick = { mostrarHistorial = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!mostrarHistorial && uiState.pedidoCreado == null) {
                WizardBottomBar(
                    pasoActual = uiState.pasoActual,
                    puedeAvanzar = uiState.puedeAvanzar(),
                    onRetroceder = { uiState.retrocederPaso() },
                    onAvanzar = { uiState.avanzarPaso() }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!mostrarHistorial) {
                WizardProgressBar(pasoActual = uiState.pasoActual)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (mostrarHistorial) {
                    HistorialPedidos(viewModel = uiState)
                } else {
                    AnimatedContent(
                        targetState = uiState.pasoActual,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInHorizontally { it } + fadeIn())
                                    .togetherWith(slideOutHorizontally { -it } + fadeOut())
                            } else {
                                (slideInHorizontally { -it } + fadeIn())
                                    .togetherWith(slideOutHorizontally { it } + fadeOut())
                            }
                        },
                        label = "wizard"
                    ) { paso ->
                        when (paso) {
                            0 -> Paso1Catalogo(viewModel = uiState)
                            1 -> Paso2Configurar(viewModel = uiState)
                            2 -> Paso3Resumen(viewModel = uiState)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardBottomBar(
    pasoActual: Int,
    puedeAvanzar: Boolean,
    onRetroceder: () -> Unit,
    onAvanzar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onRetroceder,
            enabled = pasoActual > 0
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Atrás")
        }

        if (pasoActual < 2) {
            Button(
                onClick = onAvanzar,
                enabled = puedeAvanzar
            ) {
                Text("Siguiente")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}
