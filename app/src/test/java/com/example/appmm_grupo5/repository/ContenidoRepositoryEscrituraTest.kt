package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.model.Contenido
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.network.CatalogoApi
import com.example.appmm_grupo5.network.ContenidoResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

// Crear, editar y eliminar contenido desde el panel: el rol viaja en X-Rol y cada código HTTP se traduce
class ContenidoRepositoryEscrituraTest {

    private lateinit var api: CatalogoApi
    private lateinit var repositorio: ContenidoRepository

    private val tarta = Contenido(0, "Receta", "Tarta de limón", "Pastelería", "Tarta con base crocante", 60, "Básico")
    private val respuesta = ContenidoResponse(7, "Receta", "Tarta de limón", "Pastelería", "Tarta con base crocante", 60, "Básico")

    private fun <T> error(codigo: Int): Response<T> =
        Response.error(codigo, "".toResponseBody("application/json".toMediaType()))

    @Before
    fun preparar() {
        api = mockk()
        repositorio = ContenidoRepository(api)
    }

    @Test
    fun crear_envia_el_rol_en_la_cabecera_y_devuelve_el_contenido() = runTest {
        coEvery { api.crear("CHEF", any()) } returns Response.success(201, respuesta)

        val resultado = repositorio.crear(Rol.CHEF, tarta)

        assertTrue(resultado is ResultadoCatalogo.Exito)
        assertEquals(7L, (resultado as ResultadoCatalogo.Exito).datos.id)
        coVerify { api.crear("CHEF", match { it.titulo == "Tarta de limón" && it.duracionMinutos == 60 }) }
    }

    @Test
    fun crear_con_403_devuelve_falta_de_permiso() = runTest {
        coEvery { api.crear(any(), any()) } returns error(403)

        val resultado = repositorio.crear(Rol.CLIENTE, tarta)

        assertEquals(FallaRed.Http(403), (resultado as ResultadoCatalogo.ErrorRed).falla)
        assertEquals("No tienes permiso para esta acción", resultado.mensajeError())
    }

    @Test
    fun crear_con_400_devuelve_datos_invalidos() = runTest {
        coEvery { api.crear(any(), any()) } returns error(400)

        val resultado = repositorio.crear(Rol.CHEF, tarta)

        assertEquals(FallaRed.Http(400), (resultado as ResultadoCatalogo.ErrorRed).falla)
    }

    @Test
    fun crear_con_500_devuelve_error_de_servidor() = runTest {
        coEvery { api.crear(any(), any()) } returns error(500)

        assertEquals(ResultadoCatalogo.ErrorServidor, repositorio.crear(Rol.CHEF, tarta))
    }

    @Test
    fun crear_sin_conexion_devuelve_error_de_red() = runTest {
        coEvery { api.crear(any(), any()) } throws IOException("sin red")

        val resultado = repositorio.crear(Rol.CHEF, tarta)

        assertEquals(FallaRed.SinConexion, (resultado as ResultadoCatalogo.ErrorRed).falla)
    }

    @Test
    fun actualizar_correcto_devuelve_el_contenido_editado() = runTest {
        coEvery { api.actualizar("MARKETING", 7L, any()) } returns Response.success(respuesta)

        val resultado = repositorio.actualizar(Rol.MARKETING, 7L, tarta)

        assertTrue(resultado is ResultadoCatalogo.Exito)
        coVerify { api.actualizar("MARKETING", 7L, any()) }
    }

    @Test
    fun actualizar_contenido_inexistente_devuelve_no_encontrado() = runTest {
        coEvery { api.actualizar(any(), any(), any()) } returns error(404)

        assertEquals(ResultadoCatalogo.NoEncontrado, repositorio.actualizar(Rol.CHEF, 99L, tarta))
    }

    @Test
    fun actualizar_con_timeout_devuelve_tiempo_agotado() = runTest {
        coEvery { api.actualizar(any(), any(), any()) } throws SocketTimeoutException()

        val resultado = repositorio.actualizar(Rol.CHEF, 7L, tarta)

        assertEquals(FallaRed.TiempoAgotado, (resultado as ResultadoCatalogo.ErrorRed).falla)
    }

    @Test
    fun eliminar_correcto_devuelve_exito() = runTest {
        coEvery { api.eliminar("MARKETING", 7L) } returns Response.success(204, Unit)

        assertTrue(repositorio.eliminar(Rol.MARKETING, 7L) is ResultadoCatalogo.Exito)
    }

    @Test
    fun eliminar_con_403_devuelve_falta_de_permiso() = runTest {
        coEvery { api.eliminar(any(), any()) } returns error(403)

        val resultado = repositorio.eliminar(Rol.CHEF, 7L)

        assertEquals(FallaRed.Http(403), (resultado as ResultadoCatalogo.ErrorRed).falla)
    }

    @Test
    fun eliminar_contenido_inexistente_devuelve_no_encontrado() = runTest {
        coEvery { api.eliminar(any(), any()) } returns error(404)

        assertEquals(ResultadoCatalogo.NoEncontrado, repositorio.eliminar(Rol.MARKETING, 99L))
    }
}