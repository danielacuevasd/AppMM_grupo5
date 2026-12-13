package com.example.appmm_grupo5.navigation

import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavegacionPorRolTest {

    private fun usuario(rol: Rol): Usuario =
        Usuario.crear(1L, "Camila", "camila@negocio.cl", "+56912345678", rol)

    @Test
    fun sin_sesion_la_barra_tiene_las_cuatro_pantallas_base() {
        assertEquals(
            listOf(Screen.Inicio, Screen.Aprender, Screen.Postres, Screen.Perfil),
            pantallasDeLaBarra(null)
        )
    }

    @Test
    fun ventas_ve_la_pestana_de_ventas() {
        assertTrue(Screen.Ventas in pantallasDeLaBarra(usuario(Rol.VENTAS)))
    }

    @Test
    fun los_otros_roles_no_ven_la_pestana_de_ventas() {
        listOf(Rol.CLIENTE, Rol.CHEF, Rol.MARKETING).forEach { rol ->
            assertFalse(Screen.Ventas in pantallasDeLaBarra(usuario(rol)))
        }
    }

    @Test
    fun chef_y_marketing_ven_la_pestana_del_panel() {
        listOf(Rol.CHEF, Rol.MARKETING).forEach { rol ->
            assertTrue(Screen.Panel in pantallasDeLaBarra(usuario(rol)))
        }
    }

    @Test
    fun cliente_y_ventas_no_ven_la_pestana_del_panel() {
        listOf(Rol.CLIENTE, Rol.VENTAS).forEach { rol ->
            assertFalse(Screen.Panel in pantallasDeLaBarra(usuario(rol)))
        }
    }

    @Test
    fun perfil_siempre_queda_al_final() {
        Rol.entries.forEach { rol ->
            assertEquals(Screen.Perfil, pantallasDeLaBarra(usuario(rol)).last())
        }
    }
}