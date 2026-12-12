package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.network.RecuperarRequest
import com.example.appmm_grupo5.network.RestablecerRequest
import com.example.appmm_grupo5.network.UsuarioApi
import java.io.IOException

// Resultado de cada paso, para que la pantalla sepa qué mensaje mostrar
sealed class ResultadoRecuperacion {
    data class CodigoGenerado(val codigoDemo: String) : ResultadoRecuperacion()
    object ClaveRestablecida : ResultadoRecuperacion()   // 204
    object CorreoNoRegistrado : ResultadoRecuperacion()  // 404
    object CodigoInvalido : ResultadoRecuperacion()      // 400: incorrecto, vencido o ya usado
    object ErrorRed : ResultadoRecuperacion()            // sin conexión o servidor apagado
    object ErrorServidor : ResultadoRecuperacion()       // cualquier otro código
}

// Repositorio de la recuperación de clave: habla con ms-usuarios
class RecuperacionRepository(private val api: UsuarioApi) {

    suspend fun solicitarCodigo(correo: String): ResultadoRecuperacion =
        try {
            val respuesta = api.recuperar(RecuperarRequest(normalizarCorreo(correo)))
            when {
                respuesta.isSuccessful ->
                    respuesta.body()?.let { ResultadoRecuperacion.CodigoGenerado(it.codigoDemo) }
                        ?: ResultadoRecuperacion.ErrorServidor
                respuesta.code() == 404 -> ResultadoRecuperacion.CorreoNoRegistrado
                else -> ResultadoRecuperacion.ErrorServidor
            }
        } catch (e: IOException) {
            ResultadoRecuperacion.ErrorRed
        }

    suspend fun restablecerClave(correo: String, codigo: String, clave: String): ResultadoRecuperacion =
        try {
            val respuesta = api.restablecer(RestablecerRequest(normalizarCorreo(correo), codigo.trim(), clave))
            when {
                respuesta.isSuccessful -> ResultadoRecuperacion.ClaveRestablecida
                respuesta.code() == 404 -> ResultadoRecuperacion.CorreoNoRegistrado
                respuesta.code() == 400 -> ResultadoRecuperacion.CodigoInvalido
                else -> ResultadoRecuperacion.ErrorServidor
            }
        } catch (e: IOException) {
            ResultadoRecuperacion.ErrorRed
        }

    private fun normalizarCorreo(correo: String): String = correo.trim().lowercase()
}