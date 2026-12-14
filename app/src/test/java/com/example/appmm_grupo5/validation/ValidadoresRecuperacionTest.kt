package com.example.appmm_grupo5.validation

import com.example.appmm_grupo5.model.RecuperarClaveUiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresRecuperacionTest {

    @Test
    fun codigo_de_seis_numeros_es_valido() {
        assertNull(Validadores.codigoVerificacion("123456"))
    }

    @Test
    fun codigo_vacio_tiene_error() {
        assertNotNull(Validadores.codigoVerificacion(""))
    }

    @Test
    fun codigo_con_letras_tiene_error() {
        assertNotNull(Validadores.codigoVerificacion("12a456"))
    }

    @Test
    fun codigo_con_menos_de_seis_numeros_tiene_error() {
        assertNotNull(Validadores.codigoVerificacion("12345"))
    }

    @Test
    fun solicitud_con_correo_valido_no_tiene_errores() {
        assertFalse(Validadores.validarSolicitudRecuperacion("camila@negocio.cl").hayErrores())
    }

    @Test
    fun solicitud_con_correo_invalido_tiene_error() {
        assertNotNull(Validadores.validarSolicitudRecuperacion("camilanegocio.cl").correo)
    }

    @Test
    fun restablecer_con_todo_correcto_no_tiene_errores() {
        val estado = RecuperarClaveUiState(codigo = "123456", clave = "clave1234", confirmarClave = "clave1234")
        assertFalse(Validadores.validarRestablecer(estado).hayErrores())
    }

    @Test
    fun restablecer_con_claves_distintas_marca_la_confirmacion() {
        val estado = RecuperarClaveUiState(codigo = "123456", clave = "clave1234", confirmarClave = "otra1234")
        val errores = Validadores.validarRestablecer(estado)
        assertNotNull(errores.confirmarClave)
        assertNull(errores.clave)
    }

    @Test
    fun restablecer_con_clave_debil_y_sin_codigo_marca_los_dos_campos() {
        val estado = RecuperarClaveUiState(codigo = "", clave = "abc", confirmarClave = "abc")
        val errores = Validadores.validarRestablecer(estado)
        assertTrue(errores.hayErrores())
        assertNotNull(errores.codigo)
        assertNotNull(errores.clave)
    }
}