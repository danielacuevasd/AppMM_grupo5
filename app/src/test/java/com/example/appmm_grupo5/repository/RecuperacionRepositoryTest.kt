package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.network.RecuperarRequest
import com.example.appmm_grupo5.network.RecuperarResponse
import com.example.appmm_grupo5.network.RestablecerRequest
import com.example.appmm_grupo5.network.UsuarioApi
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.UnknownHostException
import java.net.SocketTimeoutException

class RecuperacionRepositoryTest {

    private lateinit var api: UsuarioApi
    private lateinit var repositorio: RecuperacionRepository

    private fun <T> error(codigo: Int): Response<T> =
        Response.error(codigo, "".toResponseBody("application/json".toMediaType()))

    @Before
    fun preparar() {
        api = mockk()
        repositorio = RecuperacionRepository(api)
    }

    @Test
    fun solicitar_correcto_devuelve_el_codigo_y_limpia_el_correo() = runTest {
        val enviado = slot<RecuperarRequest>()
        coEvery { api.recuperar(capture(enviado)) } returns
                Response.success(RecuperarResponse("Código generado", "123456"))

        val resultado = repositorio.solicitarCodigo("  CAMILA@Negocio.cl ")

        assertEquals(ResultadoRecuperacion.CodigoGenerado("123456"), resultado)
        assertEquals("camila@negocio.cl", enviado.captured.correo)
    }

    @Test
    fun solicitar_con_correo_no_registrado_devuelve_CorreoNoRegistrado() = runTest {
        coEvery { api.recuperar(any()) } returns error(404)
        assertEquals(ResultadoRecuperacion.CorreoNoRegistrado, repositorio.solicitarCodigo("nadie@negocio.cl"))
    }

    @Test
    fun solicitar_sin_conexion_devuelve_ErrorRed() = runTest {
        coEvery { api.recuperar(any()) } throws IOException("sin red")
        assertEquals(ResultadoRecuperacion.ErrorRed(), repositorio.solicitarCodigo("camila@negocio.cl"))
    }

    @Test
    fun solicitar_con_error_del_servidor_devuelve_ErrorServidor() = runTest {
        coEvery { api.recuperar(any()) } returns error(500)
        assertEquals(ResultadoRecuperacion.ErrorServidor, repositorio.solicitarCodigo("camila@negocio.cl"))
    }

    @Test
    fun restablecer_correcto_devuelve_ClaveRestablecida_y_limpia_los_datos() = runTest {
        val enviado = slot<RestablecerRequest>()
        coEvery { api.restablecer(capture(enviado)) } returns Response.success(204, Unit)

        val resultado = repositorio.restablecerClave(" Camila@Negocio.cl ", " 123456 ", "clave1234")

        assertEquals(ResultadoRecuperacion.ClaveRestablecida, resultado)
        assertEquals("camila@negocio.cl", enviado.captured.correo)
        assertEquals("123456", enviado.captured.codigo)
    }

    @Test
    fun restablecer_con_codigo_incorrecto_devuelve_CodigoInvalido() = runTest {
        coEvery { api.restablecer(any()) } returns error(400)
        assertEquals(
            ResultadoRecuperacion.CodigoInvalido,
            repositorio.restablecerClave("camila@negocio.cl", "000000", "clave1234")
        )
    }

    @Test
    fun restablecer_con_correo_inexistente_devuelve_CorreoNoRegistrado() = runTest {
        coEvery { api.restablecer(any()) } returns error(404)
        assertEquals(
            ResultadoRecuperacion.CorreoNoRegistrado,
            repositorio.restablecerClave("nadie@negocio.cl", "123456", "clave1234")
        )
    }

    @Test
    fun restablecer_sin_conexion_devuelve_ErrorRed() = runTest {
        coEvery { api.restablecer(any()) } throws IOException("sin red")
        assertEquals(
            ResultadoRecuperacion.ErrorRed(),
            repositorio.restablecerClave("camila@negocio.cl", "123456", "clave1234")
        )
    }

    @Test
    fun solicitar_sin_dns_devuelve_SinInternet() = runTest {
        coEvery { api.recuperar(any()) } throws UnknownHostException("10.0.2.2")
        assertEquals(
            ResultadoRecuperacion.ErrorRed(FallaRed.SinInternet),
            repositorio.solicitarCodigo("camila@negocio.cl")
        )
    }

    @Test
    fun restablecer_con_timeout_devuelve_TiempoAgotado() = runTest {
        coEvery { api.restablecer(any()) } throws SocketTimeoutException("timeout")
        assertEquals(
            ResultadoRecuperacion.ErrorRed(FallaRed.TiempoAgotado),
            repositorio.restablecerClave("camila@negocio.cl", "123456", "clave1234")
        )
    }
}
