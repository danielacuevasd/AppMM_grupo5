package com.example.appmm_grupo5.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.PasoRecuperacion
import com.example.appmm_grupo5.model.RecuperarClaveUiState
import com.example.appmm_grupo5.ui.components.BotonPrincipal
import com.example.appmm_grupo5.ui.components.CampoTexto
import com.example.appmm_grupo5.ui.components.MensajeExito
import com.example.appmm_grupo5.viewmodel.RecuperarClaveViewModel
import kotlinx.coroutines.delay

// Pantalla de recuperación de clave en tres pasos. No tiene reglas: pide al ViewModel que valide
// y muestra el paso que corresponde, con una transición animada entre pasos.
@Composable
fun RecuperarClaveScreen(
    viewModel: RecuperarClaveViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    // Al terminar se muestra el check un momento y se vuelve al ingreso
    LaunchedEffect(estado.paso) {
        if (estado.paso == PasoRecuperacion.LISTO) {
            delay(1800)
            onVolver()
        }
    }

    Scaffold { innerPadding ->
        AnimatedContent(
            targetState = estado.paso,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            label = "pasoRecuperacion"
        ) { paso ->
            when (paso) {
                PasoRecuperacion.PEDIR_CODIGO -> PasoPedirCodigo(estado, viewModel, onVolver)
                PasoRecuperacion.NUEVA_CLAVE -> PasoNuevaClave(estado, viewModel)
                PasoRecuperacion.LISTO -> MensajeExito(visible = true, mensaje = "¡Clave cambiada!")
            }
        }
    }
}

@Composable
private fun PasoPedirCodigo(
    estado: RecuperarClaveUiState,
    viewModel: RecuperarClaveViewModel,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Recupera tu clave",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Escribe el correo de tu cuenta y te daremos un código de verificación.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        CampoTexto(
            valor = estado.correo,
            onValorChange = viewModel::onCorreoChange,
            etiqueta = "Correo",
            iconoInicial = Icons.Filled.Email,
            tipoTeclado = KeyboardType.Email,
            error = estado.errores.correo
        )
        if (estado.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        BotonPrincipal(
            texto = "Enviar código",
            onClick = viewModel::solicitarCodigo,
            habilitado = !estado.cargando
        )
        TextButton(onClick = onVolver) {
            Text("Volver al ingreso")
        }
    }
}

@Composable
private fun PasoNuevaClave(
    estado: RecuperarClaveUiState,
    viewModel: RecuperarClaveViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Crea tu clave nueva",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        // El MVP no envía correos: el código se muestra aquí para poder probar el flujo
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Código de demostración", style = MaterialTheme.typography.titleMedium)
                Text(estado.codigoDemo ?: "", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Como es un MVP, el código se muestra aquí en vez de enviarse por correo. Vence en 10 minutos.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        CampoTexto(
            valor = estado.codigo,
            onValorChange = viewModel::onCodigoChange,
            etiqueta = "Código de verificación",
            iconoInicial = Icons.Filled.Info,
            tipoTeclado = KeyboardType.Number,
            error = estado.errores.codigo
        )
        CampoTexto(
            valor = estado.clave,
            onValorChange = viewModel::onClaveChange,
            etiqueta = "Clave nueva",
            iconoInicial = Icons.Filled.Lock,
            esClave = true,
            error = estado.errores.clave
        )
        CampoTexto(
            valor = estado.confirmarClave,
            onValorChange = viewModel::onConfirmarClaveChange,
            etiqueta = "Confirma tu clave",
            iconoInicial = Icons.Filled.Lock,
            esClave = true,
            error = estado.errores.confirmarClave
        )
        if (estado.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        BotonPrincipal(
            texto = "Cambiar clave",
            onClick = viewModel::restablecerClave,
            habilitado = !estado.cargando
        )
        TextButton(onClick = viewModel::usarOtroCorreo) {
            Text("Usar otro correo")
        }
    }
}