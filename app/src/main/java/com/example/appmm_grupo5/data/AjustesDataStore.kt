package com.example.appmm_grupo5.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.appmm_grupo5.model.AjustesAccesibilidad
import com.example.appmm_grupo5.model.EscalaTexto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Archivo propio, distinto al de la sesión: los ajustes no se borran al cerrar sesión
val Context.ajustesDataStore by preferencesDataStore(name = "ajustes_accesibilidad")

// Guarda en el teléfono el tamaño de letra y el alto contraste
class AjustesDataStore(private val context: Context) {

    private val ESCALA_TEXTO = stringPreferencesKey("escala_texto")
    private val ALTO_CONTRASTE = booleanPreferencesKey("alto_contraste")

    fun obtener(): Flow<AjustesAccesibilidad> =
        context.ajustesDataStore.data.map { preferencias ->
            AjustesAccesibilidad(
                escalaTexto = EscalaTexto.desde(preferencias[ESCALA_TEXTO]),
                altoContraste = preferencias[ALTO_CONTRASTE] ?: false
            )
        }

    suspend fun guardarEscala(escala: EscalaTexto) {
        context.ajustesDataStore.edit { preferencias ->
            preferencias[ESCALA_TEXTO] = escala.name
        }
    }

    suspend fun guardarAltoContraste(activo: Boolean) {
        context.ajustesDataStore.edit { preferencias ->
            preferencias[ALTO_CONTRASTE] = activo
        }
    }
}