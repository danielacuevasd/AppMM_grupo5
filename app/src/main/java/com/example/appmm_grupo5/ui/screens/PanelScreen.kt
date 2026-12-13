package com.example.appmm_grupo5.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.Contenido
import com.example.appmm_grupo5.model.NivelesContenido
import com.example.appmm_grupo5.model.OpcionesPerfil
import com.example.appmm_grupo5.model.PanelUiState
import com.example.appmm_grupo5.model.TipoContenido
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.navigation.Screen
import com.example.appmm_grupo5.ui.components.BarraNavegacion
import com.example.appmm_grupo5.ui.components.BotonPrincipal
import com.example.appmm_grupo5.ui.components.CampoTexto
import com.example.appmm_grupo5.ui.components.MensajeError
import com.example.appmm_grupo5.viewmodel.MainViewModel
import com.example.appmm_grupo5.viewmodel.PanelViewModel
import kotlinx.coroutines.launch

// Panel del equipo (Chef y Marketing): formulario validado para crear o editar contenido
// y lista editable. Los botones aparecen según los permisos del usuario.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelScreen(
    viewModel: MainViewModel,
    panelViewModel: PanelViewModel,
    usuario: Usuario?,
    onContenidoCambiado: () -> Unit
) {
    val estado by panelViewModel.estado.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(usuario) { panelViewModel.fijarSolicitante(usuario) }

    // Cada cambio exitoso avisa al catálogo para que Aprender muestre la lista nueva
    LaunchedEffect(estado.version) { if (estado.version > 0) onContenidoCambiado() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            panelViewModel.descartarMensaje()
        }
    }

    estado.porEliminar?.let { contenido ->
        AlertDialog(
            onDismissRequest = panelViewModel::cancelarEliminar,
            title = { Text("Eliminar contenido") },
            text = { Text("¿Eliminar \"${contenido.titulo}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = panelViewModel::confirmarEliminar) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = panelViewModel::cancelarEliminar) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Panel del equipo") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            BarraNavegacion(
                seleccionada = Screen.Panel,
                onIrA = { destino -> viewModel.navigateTo(destino, singleTop = true) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when {
            usuario != null && !usuario.puedeGestionarContenido() -> Box(
                modifier = Modifier.padding(innerPadding).fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tu rol no tiene acceso al panel del equipo",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            estado.cargando -> Box(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            estado.errorLista != null -> MensajeError(
                mensaje = estado.errorLista ?: "",
                onReintentar = panelViewModel::cargar,
                modifier = Modifier.padding(innerPadding)
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { FormularioPanel(estado, panelViewModel) }
                item {
                    Text(
                        text = "Contenidos publicados (${estado.contenidos.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(estado.contenidos, key = { it.id }) { contenido ->
                    TarjetaContenidoPanel(
                        contenido = contenido,
                        puedeEditar = usuario?.puedeEditarContenido() == true,
                        puedeEliminar = usuario?.puedeEliminarContenido() == true,
                        onEditar = {
                            panelViewModel.editar(contenido)
                            // El formulario está arriba de la lista: se sube para que se vea que cargó
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                        onEliminar = { panelViewModel.pedirEliminar(contenido) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormularioPanel(estado: PanelUiState, viewModel: PanelViewModel) {
    val formulario = estado.formulario
    val editando = estado.editandoId != null

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editando) "Editar contenido" else "Nuevo contenido",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            SelectorChips(
                titulo = "Tipo",
                opciones = TipoContenido.todos,
                seleccionada = formulario.tipo,
                onSeleccion = viewModel::onTipoChange
            )
            CampoTexto(
                valor = formulario.titulo,
                onValorChange = viewModel::onTituloChange,
                etiqueta = "Título",
                error = estado.errores.titulo
            )
            SelectorChips(
                titulo = "Categoría",
                opciones = OpcionesPerfil.intereses,
                seleccionada = formulario.categoria,
                onSeleccion = viewModel::onCategoriaChange,
                mensajeError = estado.errores.categoria
            )
            CampoTexto(
                valor = formulario.descripcion,
                onValorChange = viewModel::onDescripcionChange,
                etiqueta = "Descripción",
                error = estado.errores.descripcion
            )
            CampoTexto(
                valor = formulario.duracion,
                onValorChange = viewModel::onDuracionChange,
                etiqueta = "Duración (minutos)",
                tipoTeclado = KeyboardType.Number,
                error = estado.errores.duracion
            )
            SelectorChips(
                titulo = "Nivel",
                opciones = NivelesContenido.todos,
                seleccionada = formulario.nivel,
                onSeleccion = viewModel::onNivelChange
            )

            estado.errorAccion?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            if (estado.guardando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            BotonPrincipal(
                texto = if (editando) "Guardar cambios" else "Crear contenido",
                onClick = viewModel::guardar,
                habilitado = !estado.guardando
            )
            if (editando) {
                TextButton(
                    onClick = viewModel::cancelarEdicion,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) { Text("Cancelar edición") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorChips(
    titulo: String,
    opciones: List<String>,
    seleccionada: String,
    onSeleccion: (String) -> Unit,
    mensajeError: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = titulo, style = MaterialTheme.typography.labelLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion == seleccionada,
                    onClick = { onSeleccion(opcion) },
                    label = { Text(opcion) }
                )
            }
        }
        if (mensajeError != null) {
            Text(
                text = mensajeError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TarjetaContenidoPanel(
    contenido: Contenido,
    puedeEditar: Boolean,
    puedeEliminar: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = contenido.titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${contenido.tipo} · ${contenido.categoria}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${contenido.duracionMinutos} min · ${contenido.nivel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (puedeEditar) {
                IconButton(onClick = onEditar) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar ${contenido.titulo}")
                }
            }
            if (puedeEliminar) {
                IconButton(onClick = onEliminar) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Eliminar ${contenido.titulo}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}