package com.example.appmm_grupo5.repository

import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.EOFException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed class FallaRed {
    object SinInternet : FallaRed()
    object TiempoAgotado : FallaRed()
    object SinConexion : FallaRed()
    object RespuestaInvalida : FallaRed()
    data class Http(val codigo: Int) : FallaRed()

    fun mensaje(servicio: String): String = when (this) {
        SinInternet -> "No se encontró el servidor. Revisa tu conexión a internet"
        TiempoAgotado -> "$servicio tardó demasiado en responder. Intenta de nuevo"
        SinConexion -> "No hay conexión con el servidor. Revisa que $servicio esté encendido"
        RespuestaInvalida -> "La respuesta de $servicio no tiene el formato esperado"
        is Http -> when (codigo) {
            400 -> "Los datos enviados no son válidos"
            401 -> "Correo o clave incorrectos"
            403 -> "No tienes permiso para esta acción"
            404 -> "No se encontró lo que buscabas"
            409 -> "Ese dato ya está registrado"
            in 500..599 -> "$servicio tuvo un problema interno (código $codigo)"
            else -> "Respuesta inesperada de $servicio (código $codigo)"
        }
    }
}

suspend fun <T> conManejoDeErrores(alFallar: (FallaRed) -> T, bloque: suspend () -> T): T =
    try {
        bloque()
    } catch (e: HttpException) {
        alFallar(FallaRed.Http(e.code()))
    } catch (e: SocketTimeoutException) {
        alFallar(FallaRed.TiempoAgotado)
    } catch (e: UnknownHostException) {
        alFallar(FallaRed.SinInternet)
    } catch (e: JsonParseException) {
        alFallar(FallaRed.RespuestaInvalida)
    } catch (e: EOFException) {
        alFallar(FallaRed.RespuestaInvalida)
    } catch (e: IOException) {
        alFallar(FallaRed.SinConexion)
    }
