package com.example.appmm_grupo5.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.appmm_grupo5.model.AjustesAccesibilidad
import com.example.appmm_grupo5.model.EscalaTexto
import com.example.appmm_grupo5.ui.theme.AppMM_grupo5Theme

// Tarjeta de ajustes de accesibilidad (tamaño de letra y alto contraste).
// No guarda nada: recibe el estado y avisa los cambios hacia afuera.
@Composable
fun AjustesAccesibilidadCard(
    ajustes: AjustesAccesibilidad,
    onCambiarEscala: (EscalaTexto) -> Unit,
    onCambiarContraste: (Boolean) -> Unit,
    onRestablecer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Accessibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Accesibilidad",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .semantics { heading() }
                )
            }
            Text(
                text = "Elige cómo quieres ver la aplicación. Se guarda en este teléfono.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(text = "Tamaño de la letra", style = MaterialTheme.typography.titleMedium)
            EscalaTexto.values().forEach { escala ->
                val seleccionada = escala == ajustes.escalaTexto
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .selectable(
                            selected = seleccionada,
                            onClick = { onCambiarEscala(escala) },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = seleccionada, onClick = null)
                    Text(
                        text = escala.etiqueta,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            InterruptorConTexto(
                titulo = "Alto contraste",
                descripcion = "Colores más oscuros y bordes marcados para leer con más facilidad",
                activo = ajustes.altoContraste,
                onCambio = onCambiarContraste
            )

            TextButton(
                onClick = onRestablecer,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Restablecer valores")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AjustesAccesibilidadCardPreview() {
    AppMM_grupo5Theme {
        AjustesAccesibilidadCard(
            ajustes = AjustesAccesibilidad(),
            onCambiarEscala = {},
            onCambiarContraste = {},
            onRestablecer = {}
        )
    }
}