package com.example.appmm_grupo5.validation

import com.example.appmm_grupo5.model.FormularioContenido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorContenidoTest {

    @Test
    fun titulo_vacio_es_obligatorio() {
        assertEquals("El título es obligatorio", ValidadorContenido.titulo("   "))
    }

    @Test
    fun titulo_muy_corto_o_muy_largo_se_rechaza() {
        assertEquals("El título debe tener al menos 3 caracteres", ValidadorContenido.titulo("ab"))
        assertEquals("El título no puede superar los 80 caracteres", ValidadorContenido.titulo("a".repeat(81)))
    }

    @Test
    fun titulo_valido_no_tiene_error() {
        assertNull(ValidadorContenido.titulo("Tarta de limón"))
    }

    @Test
    fun categoria_vacia_pide_elegir_una() {
        assertEquals("Elige una categoría", ValidadorContenido.categoria(""))
        assertNull(ValidadorContenido.categoria("Pastelería"))
    }

    @Test
    fun descripcion_se_valida_por_largo() {
        assertEquals("La descripción es obligatoria", ValidadorContenido.descripcion(""))
        assertEquals("La descripción debe tener al menos 10 caracteres", ValidadorContenido.descripcion("corta"))
        assertEquals("La descripción no puede superar los 500 caracteres", ValidadorContenido.descripcion("a".repeat(501)))
        assertNull(ValidadorContenido.descripcion("Una descripción suficientemente larga"))
    }

    @Test
    fun duracion_vacia_es_obligatoria() {
        assertEquals("La duración es obligatoria", ValidadorContenido.duracion(""))
    }

    @Test
    fun duracion_no_numerica_se_rechaza() {
        assertEquals("Escribe solo números", ValidadorContenido.duracion("abc"))
    }

    @Test
    fun duracion_fuera_de_rango_se_rechaza() {
        assertEquals("La duración debe ser de al menos 1 minuto", ValidadorContenido.duracion("0"))
        assertEquals("La duración no puede superar los 600 minutos", ValidadorContenido.duracion("601"))
        assertNull(ValidadorContenido.duracion("45"))
    }

    @Test
    fun formulario_vacio_tiene_errores_en_todos_los_campos_de_texto() {
        val errores = ValidadorContenido.validar(FormularioContenido())
        assertTrue(errores.hayErrores)
        assertEquals("El título es obligatorio", errores.titulo)
        assertEquals("Elige una categoría", errores.categoria)
        assertEquals("La descripción es obligatoria", errores.descripcion)
        assertEquals("La duración es obligatoria", errores.duracion)
    }

    @Test
    fun formulario_completo_no_tiene_errores() {
        val formulario = FormularioContenido(
            titulo = "Tarta de limón",
            categoria = "Pastelería",
            descripcion = "Tarta con base crocante y crema cítrica",
            duracion = "60"
        )
        assertFalse(ValidadorContenido.validar(formulario).hayErrores)
    }
}