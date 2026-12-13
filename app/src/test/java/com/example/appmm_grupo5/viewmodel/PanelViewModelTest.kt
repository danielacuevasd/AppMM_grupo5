package com.example.appmm_grupo5.viewmodel

import com.example.appmm_grupo5.model.Chef
import com.example.appmm_grupo5.model.Cliente
import com.example.appmm_grupo5.model.Contenido
import com.example.appmm_grupo5.model.FormularioContenido
import com.example.appmm_grupo5.model.Marketing
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.repository.ContenidoRepository
import com.example.appmm_grupo5.repository.FallaRed
import com.example.appmm_grupo5.repository.ResultadoCatalogo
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PanelViewModelTest {

    private lateinit var repositorio: ContenidoRepository

    private val chef = Chef(2L, "Tomás", "tomas@negocio.cl", "+56987654321")
    private val marketing = Marketing(3L, "Marta", "marta@mastermartini.cl", "+56922222222")
    private val cliente = Cliente(1L, "Camila", "camila@negocio.cl", "+56912345678")

    private val sables = Contenido(1, "Receta", "Sables de cacao", "Galletas", "Galleta de cacao crujiente", 45, "Básico")

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repositorio = mockk()
        coEvery { repositorio.filtrar(any(), any()) } returns ResultadoCatalogo.Exito(listOf(sables))
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    private fun vmCon(usuario: Usuario): PanelViewModel =
        PanelViewModel(repositorio).also { it.fijarSolicitante(usuario) }

    private fun llenarFormulario(vm: PanelViewModel) {
        vm.onTituloChange("Tarta de limón")
        vm.onCategoriaChange("Pastelería")
        vm.onDescripcionChange("Tarta con base crocante y crema cítrica")
        vm.onDuracionChange("60")
    }

    @Test
    fun chef_ve_la_lista_al_entrar_al_panel() {
        val vm = vmCon(chef)

        val estado = vm.estado.value
        assertFalse(estado.cargando)
        assertEquals(listOf(sables), estado.contenidos)
        assertNull(estado.errorLista)
    }

    @Test
    fun un_cliente_no_entra_al_panel_ni_llama_al_servidor() {
        val vm = vmCon(cliente)

        assertEquals("Tu rol no tiene acceso al panel del equipo", vm.estado.value.errorLista)
        assertTrue(vm.estado.value.contenidos.isEmpty())
        coVerify(exactly = 0) { repositorio.filtrar(any(), any()) }
    }

    @Test
    fun si_falla_la_red_al_cargar_muestra_el_mensaje_del_servicio() {
        coEvery { repositorio.filtrar(any(), any()) } returns ResultadoCatalogo.ErrorRed(FallaRed.SinConexion)

        val vm = vmCon(chef)

        assertTrue(vm.estado.value.errorLista!!.contains("ms-catalogo"))
    }

    @Test
    fun la_validacion_aparece_mientras_se_escribe() {
        val vm = vmCon(chef)

        vm.onTituloChange("ab")
        assertNotNull(vm.estado.value.errores.titulo)

        vm.onTituloChange("abc")
        assertNull(vm.estado.value.errores.titulo)
    }

    @Test
    fun la_duracion_solo_acepta_digitos() {
        val vm = vmCon(chef)

        vm.onDuracionChange("1a2b")

        assertEquals("12", vm.estado.value.formulario.duracion)
    }

    @Test
    fun guardar_con_el_formulario_vacio_muestra_errores_y_no_llama_al_servidor() {
        val vm = vmCon(chef)

        vm.guardar()

        assertTrue(vm.estado.value.errores.hayErrores)
        coVerify(exactly = 0) { repositorio.crear(any(), any()) }
    }

    @Test
    fun crear_correcto_limpia_el_formulario_avisa_y_recarga_la_lista() {
        coEvery { repositorio.crear(Rol.CHEF, any()) } returns
                ResultadoCatalogo.Exito(sables.copy(id = 7, titulo = "Tarta de limón"))
        val vm = vmCon(chef)
        llenarFormulario(vm)

        vm.guardar()

        val estado = vm.estado.value
        assertEquals("Contenido creado", estado.mensaje)
        assertEquals(1, estado.version)
        assertEquals(FormularioContenido(), estado.formulario)
        assertFalse(estado.guardando)
        coVerify(exactly = 2) { repositorio.filtrar(any(), any()) }
    }

    @Test
    fun crear_con_403_muestra_el_permiso_y_conserva_lo_escrito() {
        coEvery { repositorio.crear(any(), any()) } returns ResultadoCatalogo.ErrorRed(FallaRed.Http(403))
        val vm = vmCon(chef)
        llenarFormulario(vm)

        vm.guardar()

        val estado = vm.estado.value
        assertEquals("No tienes permiso para esta acción", estado.errorAccion)
        assertEquals("Tarta de limón", estado.formulario.titulo)
        assertEquals(0, estado.version)
    }

    @Test
    fun un_cliente_no_puede_crear_aunque_llegue_a_llamar_guardar() {
        val vm = PanelViewModel(repositorio).also { it.fijarSolicitante(cliente) }
        llenarFormulario(vm)

        vm.guardar()

        assertEquals("Tu rol no permite crear contenidos", vm.estado.value.errorAccion)
        coVerify(exactly = 0) { repositorio.crear(any(), any()) }
    }

    @Test
    fun editar_carga_el_formulario_y_guardar_usa_actualizar() {
        coEvery { repositorio.actualizar(Rol.CHEF, 1L, any()) } returns ResultadoCatalogo.Exito(sables)
        val vm = vmCon(chef)

        vm.editar(sables)
        assertEquals(1L, vm.estado.value.editandoId)
        assertEquals("Sables de cacao", vm.estado.value.formulario.titulo)
        assertEquals("45", vm.estado.value.formulario.duracion)

        vm.guardar()

        coVerify { repositorio.actualizar(Rol.CHEF, 1L, any()) }
        assertEquals("Cambios guardados", vm.estado.value.mensaje)
        assertNull(vm.estado.value.editandoId)
    }

    @Test
    fun cancelar_la_edicion_vuelve_al_formulario_vacio() {
        val vm = vmCon(chef)
        vm.editar(sables)

        vm.cancelarEdicion()

        assertNull(vm.estado.value.editandoId)
        assertEquals(FormularioContenido(), vm.estado.value.formulario)
    }

    @Test
    fun el_chef_no_puede_eliminar() {
        val vm = vmCon(chef)

        vm.pedirEliminar(sables)

        assertNull(vm.estado.value.porEliminar)
        assertEquals("Tu rol no permite eliminar contenidos", vm.estado.value.errorAccion)
    }

    @Test
    fun marketing_elimina_despues_de_confirmar() {
        coEvery { repositorio.eliminar(Rol.MARKETING, 1L) } returns ResultadoCatalogo.Exito(Unit)
        val vm = vmCon(marketing)

        vm.pedirEliminar(sables)
        assertEquals(sables, vm.estado.value.porEliminar)

        vm.confirmarEliminar()

        val estado = vm.estado.value
        assertNull(estado.porEliminar)
        assertEquals("Contenido eliminado", estado.mensaje)
        assertEquals(1, estado.version)
        coVerify { repositorio.eliminar(Rol.MARKETING, 1L) }
    }

    @Test
    fun cancelar_la_confirmacion_no_elimina_nada() {
        val vm = vmCon(marketing)

        vm.pedirEliminar(sables)
        vm.cancelarEliminar()

        assertNull(vm.estado.value.porEliminar)
        coVerify(exactly = 0) { repositorio.eliminar(any(), any()) }
    }

    @Test
    fun eliminar_algo_que_ya_no_existe_avisa_y_recarga_la_lista() {
        coEvery { repositorio.eliminar(any(), any()) } returns ResultadoCatalogo.NoEncontrado
        val vm = vmCon(marketing)

        vm.pedirEliminar(sables)
        vm.confirmarEliminar()

        assertEquals("No se encontró el contenido", vm.estado.value.errorAccion)
        assertEquals(0, vm.estado.value.version)
        coVerify(exactly = 2) { repositorio.filtrar(any(), any()) }
    }
}