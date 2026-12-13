package com.example.appmm_grupo5.repository

import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class FallaRedTest {

    private suspend fun fallaDe(excepcion: Exception): FallaRed? =
        conManejoDeErrores<FallaRed?>({ it }) { throw excepcion }

    @Test
    fun sin_errores_devuelve_el_resultado_del_bloque() = runTest {
        val resultado = conManejoDeErrores({ "falló" }) { "ok" }
        assertEquals("ok", resultado)
    }

    @Test
    fun http_exception_conserva_el_codigo() = runTest {
        val respuesta = Response.error<Any>(503, "".toResponseBody("application/json".toMediaType()))
        assertEquals(FallaRed.Http(503), fallaDe(HttpException(respuesta)))
    }

    @Test
    fun socket_timeout_es_tiempo_agotado() = runTest {
        assertEquals(FallaRed.TiempoAgotado, fallaDe(SocketTimeoutException("timeout")))
    }

    @Test
    fun unknown_host_es_sin_internet() = runTest {
        assertEquals(FallaRed.SinInternet, fallaDe(UnknownHostException("10.0.2.2")))
    }

    @Test
    fun json_malformado_es_respuesta_invalida() = runTest {
        assertEquals(FallaRed.RespuestaInvalida, fallaDe(JsonSyntaxException("Expected BEGIN_OBJECT")))
    }

    @Test
    fun respuesta_cortada_es_respuesta_invalida() = runTest {
        assertEquals(FallaRed.RespuestaInvalida, fallaDe(EOFException("End of input")))
    }

    @Test
    fun servidor_apagado_es_sin_conexion() = runTest {
        assertEquals(FallaRed.SinConexion, fallaDe(ConnectException("Connection refused")))
        assertEquals(FallaRed.SinConexion, fallaDe(IOException("sin red")))
    }

    @Test(expected = IllegalStateException::class)
    fun otros_errores_no_se_esconden() = runTest {
        fallaDe(IllegalStateException("error de programación"))
    }

    @Test
    fun cada_falla_tiene_su_propio_mensaje() {
        val mensajes = listOf(
            FallaRed.SinInternet,
            FallaRed.TiempoAgotado,
            FallaRed.SinConexion,
            FallaRed.RespuestaInvalida,
            FallaRed.Http(500)
        ).map { it.mensaje("ms-catalogo") }
        assertEquals(5, mensajes.toSet().size)
    }

    @Test
    fun el_mensaje_nombra_al_servicio() {
        assertEquals(
            "No hay conexión con el servidor. Revisa que ms-usuarios esté encendido",
            FallaRed.SinConexion.mensaje("ms-usuarios")
        )
        assertTrue(FallaRed.TiempoAgotado.mensaje("ms-catalogo").startsWith("ms-catalogo"))
    }

    @Test
    fun los_codigos_http_tienen_mensajes_distintos() {
        assertEquals("Los datos enviados no son válidos", FallaRed.Http(400).mensaje("x"))
        assertEquals("No tienes permiso para esta acción", FallaRed.Http(403).mensaje("x"))
        assertEquals("No se encontró lo que buscabas", FallaRed.Http(404).mensaje("x"))
        assertEquals("Ese dato ya está registrado", FallaRed.Http(409).mensaje("x"))
        assertEquals("ms-catalogo tuvo un problema interno (código 500)", FallaRed.Http(500).mensaje("ms-catalogo"))
        assertEquals("Respuesta inesperada de x (código 418)", FallaRed.Http(418).mensaje("x"))
    }
}
