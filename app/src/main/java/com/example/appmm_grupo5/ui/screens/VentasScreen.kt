package com.example.appmm_grupo5.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.navigation.Screen
import com.example.appmm_grupo5.ui.components.BarraNavegacion
import com.example.appmm_grupo5.ui.components.MensajeError
import com.example.appmm_grupo5.viewmodel.MainViewModel
import com.example.appmm_grupo5.viewmodel.VentasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentasScreen(
    viewModel: MainViewModel,
    ventasViewModel: VentasViewModel,
    usuario: Usuario?
) {
    val estado by ventasViewModel.estado.collectAsState()

    LaunchedEffect(usuario) { ventasViewModel.fijarSolicitante(usuario) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Usuarios por rol") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            BarraNavegacion(
                seleccionada = Screen.Ventas,
                onIrA = { destino -> viewModel.navigateTo(destino, singleTop = true) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = estado.filtro == null,
                    onClick = { ventasViewModel.onFiltroChange(null) },
                    label = { Text("Todos") }
                )
                Rol.entries.forEach { rol ->
                    FilterChip(
                        selected = estado.filtro == rol,
                        onClick = { ventasViewModel.onFiltroChange(rol) },
                        label = { Text(rol.etiqueta) }
                    )
                }
            }

            when {
                estado.cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                estado.error != null -> MensajeError(
                    mensaje = estado.error ?: "",
                    onReintentar = ventasViewModel::cargar
                )
                estado.usuarios.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No hay usuarios con el rol ${estado.filtro?.etiqueta ?: ""}".trim(),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    Text(
                        text = resumen(estado.usuarios.size, estado.conteoPorRol, estado.filtro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(estado.usuarios, key = { it.id }) { usuarioLista ->
                            TarjetaUsuario(usuarioLista)
                        }
                    }
                }
            }
        }
    }
}

private fun resumen(total: Int, conteo: Map<Rol, Int>, filtro: Rol?): String {
    val encabezado = if (total == 1) "1 usuario" else "$total usuarios"
    if (filtro != null) return encabezado
    val detalle = Rol.entries
        .filter { (conteo[it] ?: 0) > 0 }
        .joinToString(" · ") { "${it.etiqueta}: ${conteo[it]}" }
    return "$encabezado ($detalle)"
}

@Composable
private fun TarjetaUsuario(usuario: Usuario) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = usuario.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = usuario.correo, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Rol: ${usuario.rol.etiqueta}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
