package com.example.appmm_grupo5.viewmodel

import com.example.appmm_grupo5.model.Chef
import com.example.appmm_grupo5.model.Cliente
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Ventas
import com.example.appmm_grupo5.repository.ResultadoListaUsuarios
import com.example.appmm_grupo5.repository.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.example.appmm_grupo5.repository.FallaRed

@OptIn(ExperimentalCoroutinesApi::class)
class VentasViewModelTest {

    private lateinit var repositorio: UsuarioRepository

    private val vendedora = Ventas(10L, "Paula", "paula@mastermartini.cl", "+56911111111")
    private val cliente = Cliente(1L, "Camila", "camila@negocio.cl", "+56912345678")
    private val chef = Chef(2L, "Tomás", "tomas@negocio.cl", "+56987654321")

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repositorio = mockk()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun ventas_carga_todos_los_usuarios_y_cuenta_por_rol() {
        coEvery { repositorio.listarPorRol(Rol.VENTAS, null) } returns
            ResultadoListaUsuarios.Exito(listOf(cliente, chef, vendedora))
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)

        val estado = vm.estado.value
        assertEquals(3, estado.usuarios.size)
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertEquals(1, estado.conteoPorRol[Rol.CHEF])
        assertEquals(1, estado.conteoPorRol[Rol.CLIENTE])
    }

    @Test
    fun cambiar_el_filtro_pide_solo_ese_rol() {
        coEvery { repositorio.listarPorRol(Rol.VENTAS, any()) } returns ResultadoListaUsuarios.Exito(listOf(chef))
        val vm = VentasViewModel(repositorio)
        vm.fijarSolicitante(vendedora)

        vm.onFiltroChange(Rol.CHEF)

        assertEquals(Rol.CHEF, vm.estado.value.filtro)
        coVerify { repositorio.listarPorRol(Rol.VENTAS, Rol.CHEF) }
    }

    @Test
    fun un_rol_sin_permiso_no_llama_al_servidor() {
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(cliente)

        assertEquals("Solo el rol Ventas puede ver esta información", vm.estado.value.error)
        assertTrue(vm.estado.value.usuarios.isEmpty())
        coVerify(exactly = 0) { repositorio.listarPorRol(any(), any()) }
    }

    @Test
    fun sin_sesion_muestra_error_de_permiso() {
        val vm = VentasViewModel(repositorio)

        vm.cargar()

        assertEquals("Solo el rol Ventas puede ver esta información", vm.estado.value.error)
    }

    @Test
    fun servidor_responde_403_muestra_mensaje_de_permiso() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.SinPermiso
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)

        assertEquals("Tu rol no tiene permiso para ver los usuarios", vm.estado.value.error)
    }

    @Test
    fun sin_conexion_muestra_error_y_reintentar_vuelve_a_cargar() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.ErrorRed()
        val vm = VentasViewModel(repositorio)
        vm.fijarSolicitante(vendedora)
        assertEquals("No hay conexión con el servidor. Revisa que ms-usuarios esté encendido", vm.estado.value.error)

        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.Exito(listOf(cliente))
        vm.cargar()

        assertNull(vm.estado.value.error)
        assertEquals(1, vm.estado.value.usuarios.size)
    }

    @Test
    fun error_del_servidor_muestra_mensaje_generico() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.ErrorServidor
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)

        assertEquals("El servidor no respondió correctamente. Intenta de nuevo", vm.estado.value.error)
    }

    @Test
    fun lista_vacia_queda_sin_error() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.Exito(emptyList())
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)

        assertTrue(vm.estado.value.usuarios.isEmpty())
        assertNull(vm.estado.value.error)
    }

    @Test
    fun el_mismo_solicitante_no_recarga_dos_veces() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns ResultadoListaUsuarios.Exito(listOf(cliente))
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)
        vm.fijarSolicitante(vendedora)

        coVerify(exactly = 1) { repositorio.listarPorRol(any(), any()) }
    }

    @Test
    fun timeout_muestra_su_propio_mensaje() {
        coEvery { repositorio.listarPorRol(any(), any()) } returns
            ResultadoListaUsuarios.ErrorRed(FallaRed.TiempoAgotado)
        val vm = VentasViewModel(repositorio)

        vm.fijarSolicitante(vendedora)

        assertEquals("ms-usuarios tardó demasiado en responder. Intenta de nuevo", vm.estado.value.error)
    }
}
