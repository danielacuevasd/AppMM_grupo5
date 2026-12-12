package com.example.appmm_grupo5.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AjustesAccesibilidadTest {

    @Test
    fun escala_se_recupera_por_su_nombre_guardado() {
        assertEquals(EscalaTexto.GRANDE, EscalaTexto.desde("GRANDE"))
        assertEquals(EscalaTexto.MUY_GRANDE, EscalaTexto.desde("MUY_GRANDE"))
    }

    @Test
    fun escala_con_valor_nulo_o_desconocido_vuelve_a_normal() {
        assertEquals(EscalaTexto.NORMAL, EscalaTexto.desde(null))
        assertEquals(EscalaTexto.NORMAL, EscalaTexto.desde("ENORME"))
    }

    @Test
    fun escala_se_recupera_por_su_etiqueta() {
        assertEquals(EscalaTexto.MUY_GRANDE, EscalaTexto.desdeEtiqueta("Muy grande"))
        assertEquals(EscalaTexto.NORMAL, EscalaTexto.desdeEtiqueta("otra cosa"))
    }

    @Test
    fun los_factores_crecen_y_normal_no_cambia_el_tamano() {
        assertEquals(1.0f, EscalaTexto.NORMAL.factor, 0.001f)
        assertTrue(EscalaTexto.GRANDE.factor > EscalaTexto.NORMAL.factor)
        assertTrue(EscalaTexto.MUY_GRANDE.factor > EscalaTexto.GRANDE.factor)
    }

    @Test
    fun los_ajustes_por_defecto_no_cambian_nada() {
        val ajustes = AjustesAccesibilidad()
        assertEquals(EscalaTexto.NORMAL, ajustes.escalaTexto)
        assertFalse(ajustes.altoContraste)
    }

    @Test
    fun la_escala_final_multiplica_la_del_sistema() {
        val ajustes = AjustesAccesibilidad(escalaTexto = EscalaTexto.GRANDE)
        assertEquals(1.15f, ajustes.fontScaleFinal(1.0f), 0.001f)
        assertEquals(1.38f, ajustes.fontScaleFinal(1.2f), 0.001f)
    }

    @Test
    fun la_escala_final_respeta_el_limite() {
        val ajustes = AjustesAccesibilidad(escalaTexto = EscalaTexto.MUY_GRANDE)
        assertEquals(AjustesAccesibilidad.LIMITE_FONT_SCALE, ajustes.fontScaleFinal(1.8f), 0.001f)
    }
}