package com.example.appmm_grupo5.navigation

import androidx.compose.runtime.compositionLocalOf
import com.example.appmm_grupo5.model.Usuario

val LocalUsuarioActual = compositionLocalOf<Usuario?> { null }

fun pantallasDeLaBarra(usuario: Usuario?): List<Screen> = buildList {
    add(Screen.Inicio)
    add(Screen.Aprender)
    add(Screen.Postres)
    if (usuario?.puedeVerSegmentacion() == true) add(Screen.Ventas)
    add(Screen.Perfil)
}
