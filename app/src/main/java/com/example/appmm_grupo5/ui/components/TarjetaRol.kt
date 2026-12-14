package com.example.appmm_grupo5.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.Usuario

@Composable
fun TarjetaRol(usuario: Usuario, modifier: Modifier = Modifier) {
    val permisos = listOf(
        "Crear contenido" to usuario.puedeCrearContenido(),
        "Editar contenido" to usuario.puedeEditarContenido(),
        "Eliminar contenido" to usuario.puedeEliminarContenido(),
        "Ver segmentación de usuarios" to usuario.puedeVerSegmentacion()
    )
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "Rol: ${usuario.rol.etiqueta}", style = MaterialTheme.typography.titleMedium)
            Text(text = usuario.descripcionPermisos(), style = MaterialTheme.typography.bodyMedium)
            permisos.forEach { (permiso, permitido) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (permitido) Icons.Filled.Check else Icons.Filled.Close,
                        contentDescription = if (permitido) "Permitido" else "No permitido",
                        tint = if (permitido) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = permiso,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}
