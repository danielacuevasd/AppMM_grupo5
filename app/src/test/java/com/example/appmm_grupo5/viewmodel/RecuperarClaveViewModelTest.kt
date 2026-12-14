package com.example.appmm_grupo5.viewmodel

import com.example.appmm_grupo5.model.PasoRecuperacion
import com.example.appmm_grupo5.repository.RecuperacionRepository
import com.example.appmm_grupo5.repository.ResultadoRecuperacion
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarClaveViewModelTest {

    private lateinit var repositorio: RecuperacionRepository
    private lateinit var vm: RecuperarClaveViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repositorio = mockk()
        vm = RecuperarClaveViewModel(repositorio)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    // Deja el ViewModel en el paso 2 con el código "123456"
    private fun irAlPaso2() {
        coEvery { repositorio.solicitarCodigo(any()) } returns ResultadoRecuperacion.CodigoGenerado("123456")
        vm.onCorreoChange("camila@negocio.cl")
        vm.solicitarCodigo()
    }

    @Test
    fun correo_invalido_no_llama_al_servidor_y_muestra_el_error() {
        vm.onCorreoChange("camilanegocio.cl")
        vm.solicitarCodigo()

        assertNotNull(vm.estado.value.errores.correo)
        assertEquals(PasoRecuperacion.PEDIR_CODIGO, vm.estado.value.paso)
        coVerify(exactly = 0) { repositorio.solicitarCodigo(any()) }
    }

    @Test
    fun correo_vacio_marca_error_al_presionar_el_boton() {
        vm.solicitarCodigo()
        assertNotNull(vm.estado.value.errores.correo)
    }

    @Test
    fun solicitar_correcto_pasa_al_paso_2_con_el_codigo() {
        irAlPaso2()

        assertEquals(PasoRecuperacion.NUEVA_CLAVE, vm.estado.value.paso)
        assertEquals("123456", vm.estado.value.codigoDemo)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun correo_no_registrado_se_queda_en_el_paso_1_con_mensaje() {
        coEvery { repositorio.solicitarCodigo(any()) } returns ResultadoRecuperacion.CorreoNoRegistrado
        vm.onCorreoChange("nadie@negocio.cl")
        vm.solicitarCodigo()

        assertEquals(PasoRecuperacion.PEDIR_CODIGO, vm.estado.value.paso)
        assertEquals("No existe una cuenta con ese correo", vm.estado.value.errores.correo)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun sin_conexion_muestra_mensaje_de_conexion() {
        coEvery { repositorio.solicitarCodigo(any()) } returns ResultadoRecuperacion.ErrorRed()
        vm.onCorreoChange("camila@negocio.cl")
        vm.solicitarCodigo()

        assertEquals("No hay conexión con el servidor. Revisa que ms-usuarios esté encendido", vm.estado.value.errores.correo)
    }

    @Test
    fun restablecer_con_datos_invalidos_no_llama_al_servidor() {
        irAlPaso2()
        vm.onCodigoChange("12")
        vm.onClaveChange("abc")
        vm.onConfirmarClaveChange("abd")
        vm.restablecerClave()

        assertNotNull(vm.estado.value.errores.codigo)
        assertNotNull(vm.estado.value.errores.clave)
        assertNotNull(vm.estado.value.errores.confirmarClave)
        coVerify(exactly = 0) { repositorio.restablecerClave(any(), any(), any()) }
    }

    @Test
    fun restablecer_correcto_termina_en_el_paso_listo() {
        irAlPaso2()
        coEvery { repositorio.restablecerClave("camila@negocio.cl", "123456", "clave1234") } returns
                ResultadoRecuperacion.ClaveRestablecida
        vm.onCodigoChange("123456")
        vm.onClaveChange("clave1234")
        vm.onConfirmarClaveChange("clave1234")
        vm.restablecerClave()

        assertEquals(PasoRecuperacion.LISTO, vm.estado.value.paso)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun codigo_incorrecto_muestra_error_en_el_campo_del_codigo() {
        irAlPaso2()
        coEvery { repositorio.restablecerClave(any(), any(), any()) } returns ResultadoRecuperacion.CodigoInvalido
        vm.onCodigoChange("000000")
        vm.onClaveChange("clave1234")
        vm.onConfirmarClaveChange("clave1234")
        vm.restablecerClave()

        assertEquals(PasoRecuperacion.NUEVA_CLAVE, vm.estado.value.paso)
        assertEquals("El código es incorrecto o venció", vm.estado.value.errores.codigo)
    }

    @Test
    fun al_cambiar_la_clave_se_vuelve_a_revisar_la_confirmacion() {
        vm.onClaveChange("clave1234")
        vm.onConfirmarClaveChange("clave1234")
        assertNull(vm.estado.value.errores.confirmarClave)

        vm.onClaveChange("otraclave99")
        assertEquals("Las claves no coinciden", vm.estado.value.errores.confirmarClave)
    }

    @Test
    fun usar_otro_correo_vuelve_al_paso_1_con_el_formulario_limpio() {
        irAlPaso2()
        vm.usarOtroCorreo()

        assertEquals(PasoRecuperacion.PEDIR_CODIGO, vm.estado.value.paso)
        assertEquals("", vm.estado.value.correo)
        assertNull(vm.estado.value.codigoDemo)
    }
}