package com.example.appmm_grupo5.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.AjustesAccesibilidad
import com.example.appmm_grupo5.model.EscalaTexto
import com.example.appmm_grupo5.repository.ResultadoUsuario
import com.example.appmm_grupo5.ui.components.AjustesAccesibilidadCard
import com.example.appmm_grupo5.ui.components.CuentaUsuario
import com.example.appmm_grupo5.ui.theme.AppMM_grupo5Theme
import kotlinx.coroutines.launch

// Pantalla de Ajustes: reúne lo que no es del negocio, sino de la persona y de la app.
// - Mi cuenta: editar los datos y eliminar la cuenta (ms-usuarios).
// - Accesibilidad: tamaño de letra y alto contraste.
// No tiene reglas: recibe el estado y avisa los cambios hacia afuera.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AjustesScreen(
    nombreUsuario: String = "",
    telefonoUsuario: String = "",
    onActualizarCuenta: (String, String, String?, (ResultadoUsuario) -> Unit) -> Unit = { _, _, _, _ -> },
    onEliminarCuenta: ((ResultadoUsuario) -> Unit) -> Unit = {},
    ajustesAccesibilidad: AjustesAccesibilidad = AjustesAccesibilidad(),
    onCambiarEscalaTexto: (EscalaTexto) -> Unit = {},
    onCambiarAltoContraste: (Boolean) -> Unit = {},
    onRestablecerAccesibilidad: () -> Unit = {},
    onVolver: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // En tablet no se estira: se limita el ancho y queda centrado
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Mi cuenta",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { heading() }
                )
                CuentaUsuario(
                    nombre = nombreUsuario,
                    telefono = telefonoUsuario,
                    onActualizar = onActualizarCuenta,
                    onEliminar = onEliminarCuenta,
                    onMensaje = { mensaje -> scope.launch { snackbarHostState.showSnackbar(mensaje) } }
                )

                Spacer(modifier = Modifier.height(16.dp))

                AjustesAccesibilidadCard(
                    ajustes = ajustesAccesibilidad,
                    onCambiarEscala = onCambiarEscalaTexto,
                    onCambiarContraste = onCambiarAltoContraste,
                    onRestablecer = onRestablecerAccesibilidad
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AjustesScreenPreview() {
    AppMM_grupo5Theme {
        AjustesScreen(nombreUsuario = "Camila", telefonoUsuario = "+56912345678")
    }
}