package com.example.appmm_grupo5.viewmodel

import android.app.Application
import com.example.appmm_grupo5.data.AjustesDataStore
import com.example.appmm_grupo5.model.AjustesAccesibilidad
import com.example.appmm_grupo5.model.EscalaTexto
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// El almacén de DataStore está mockeado: se prueba solo la lógica del ViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class AccesibilidadViewModelTest {

    private lateinit var almacen: AjustesDataStore
    private lateinit var fuente: MutableStateFlow<AjustesAccesibilidad>
    private val aplicacion = mockk<Application>(relaxed = true)

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        fuente = MutableStateFlow(AjustesAccesibilidad())
        almacen = mockk(relaxed = true)
        every { almacen.obtener() } returns fuente
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun al_inicio_los_ajustes_son_los_normales() {
        val vm = AccesibilidadViewModel(aplicacion, almacen)

        assertEquals(EscalaTexto.NORMAL, vm.ajustes.value.escalaTexto)
        assertFalse(vm.ajustes.value.altoContraste)
    }

    @Test
    fun refleja_lo_que_hay_guardado_en_el_telefono() {
        val vm = AccesibilidadViewModel(aplicacion, almacen)

        fuente.value = AjustesAccesibilidad(EscalaTexto.MUY_GRANDE, true)

        assertEquals(EscalaTexto.MUY_GRANDE, vm.ajustes.value.escalaTexto)
        assertTrue(vm.ajustes.value.altoContraste)
    }

    @Test
    fun cambiar_la_escala_la_guarda() {
        val vm = AccesibilidadViewModel(aplicacion, almacen)

        vm.cambiarEscala(EscalaTexto.GRANDE)

        coVerify { almacen.guardarEscala(EscalaTexto.GRANDE) }
    }

    @Test
    fun cambiar_el_alto_contraste_lo_guarda() {
        val vm = AccesibilidadViewModel(aplicacion, almacen)

        vm.cambiarAltoContraste(true)

        coVerify { almacen.guardarAltoContraste(true) }
    }

    @Test
    fun restablecer_vuelve_a_tamano_normal_y_sin_alto_contraste() {
        val vm = AccesibilidadViewModel(aplicacion, almacen)

        vm.restablecer()

        coVerify { almacen.guardarEscala(EscalaTexto.NORMAL) }
        coVerify { almacen.guardarAltoContraste(false) }
    }
}