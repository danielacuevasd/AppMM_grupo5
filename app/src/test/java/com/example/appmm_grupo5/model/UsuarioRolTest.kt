package com.example.appmm_grupo5.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRolTest {

    private fun usuario(rol: Rol): Usuario =
        Usuario.crear(1L, "Camila", "camila@negocio.cl", "+56912345678", rol)

    @Test
    fun crear_devuelve_la_subclase_de_cada_rol() {
        assertTrue(usuario(Rol.CLIENTE) is Cliente)
        assertTrue(usuario(Rol.CHEF) is Chef)
        assertTrue(usuario(Rol.MARKETING) is Marketing)
        assertTrue(usuario(Rol.VENTAS) is Ventas)
    }

    @Test
    fun cada_subclase_conserva_los_datos_y_su_rol() {
        val chef = usuario(Rol.CHEF)
        assertEquals(1L, chef.id)
        assertEquals("Camila", chef.nombre)
        assertEquals(Rol.CHEF, chef.rol)
    }

    @Test
    fun cliente_no_tiene_permisos_de_equipo() {
        val cliente = usuario(Rol.CLIENTE)
        assertFalse(cliente.puedeCrearContenido())
        assertFalse(cliente.puedeEditarContenido())
        assertFalse(cliente.puedeEliminarContenido())
        assertFalse(cliente.puedeVerSegmentacion())
        assertFalse(cliente.puedeGestionarContenido())
    }

    @Test
    fun chef_crea_y_edita_pero_no_elimina() {
        val chef = usuario(Rol.CHEF)
        assertTrue(chef.puedeCrearContenido())
        assertTrue(chef.puedeEditarContenido())
        assertFalse(chef.puedeEliminarContenido())
        assertFalse(chef.puedeVerSegmentacion())
        assertTrue(chef.puedeGestionarContenido())
    }

    @Test
    fun marketing_crea_edita_y_elimina() {
        val marketing = usuario(Rol.MARKETING)
        assertTrue(marketing.puedeCrearContenido())
        assertTrue(marketing.puedeEditarContenido())
        assertTrue(marketing.puedeEliminarContenido())
        assertFalse(marketing.puedeVerSegmentacion())
    }

    @Test
    fun ventas_solo_ve_la_segmentacion() {
        val ventas = usuario(Rol.VENTAS)
        assertTrue(ventas.puedeVerSegmentacion())
        assertFalse(ventas.puedeGestionarContenido())
    }

    @Test
    fun cada_rol_describe_sus_permisos_de_forma_distinta() {
        val descripciones = Rol.entries.map { usuario(it).descripcionPermisos() }
        assertEquals(4, descripciones.toSet().size)
    }

    @Test
    fun rol_desde_texto_acepta_mayusculas_minusculas_y_espacios() {
        assertEquals(Rol.CHEF, Rol.desde("CHEF"))
        assertEquals(Rol.VENTAS, Rol.desde(" ventas "))
        assertEquals(Rol.MARKETING, Rol.desde("Marketing"))
    }

    @Test
    fun rol_desconocido_o_nulo_queda_como_cliente() {
        assertEquals(Rol.CLIENTE, Rol.desde(null))
        assertEquals(Rol.CLIENTE, Rol.desde("ADMIN"))
    }

    @Test
    fun rol_desde_etiqueta_busca_por_el_texto_visible() {
        assertEquals(Rol.CHEF, Rol.desdeEtiqueta("Chef"))
        assertNull(Rol.desdeEtiqueta("Otro"))
    }
}
