package com.example.appmm_grupo5.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.appmm_grupo5.navigation.LocalUsuarioActual
import com.example.appmm_grupo5.navigation.Screen
import com.example.appmm_grupo5.navigation.pantallasDeLaBarra

private fun etiqueta(screen: Screen): String = when (screen) {
    Screen.Aprender -> "Aprender"
    Screen.Postres -> "Postres"
    Screen.Panel -> "Panel"
    Screen.Ventas -> "Ventas"
    Screen.Perfil -> "Perfil"
    else -> "Inicio"
}

private fun icono(screen: Screen): ImageVector = when (screen) {
    Screen.Aprender -> Icons.AutoMirrored.Filled.MenuBook
    Screen.Postres -> Icons.Filled.Cake
    Screen.Panel -> Icons.Filled.Edit
    Screen.Ventas -> Icons.Filled.Groups
    Screen.Perfil -> Icons.Filled.Person
    else -> Icons.Filled.Home
}

@Composable
fun BarraNavegacion(
    seleccionada: Screen,
    onIrA: (Screen) -> Unit
) {
    val usuario = LocalUsuarioActual.current
    NavigationBar {
        pantallasDeLaBarra(usuario).forEach { screen ->
            NavigationBarItem(
                selected = screen == seleccionada,
                onClick = { onIrA(screen) },
                label = { Text(etiqueta(screen)) },
                icon = { Icon(icono(screen), contentDescription = etiqueta(screen)) }
            )
        }
    }
}