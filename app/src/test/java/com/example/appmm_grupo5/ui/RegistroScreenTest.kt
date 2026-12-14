package com.example.appmm_grupo5.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.appmm_grupo5.model.Chef
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.repository.ResultadoUsuario
import com.example.appmm_grupo5.ui.screens.RegistroScreen
import com.example.appmm_grupo5.ui.theme.AppMM_grupo5Theme
import com.example.appmm_grupo5.viewmodel.UsuarioViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class RegistroScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private val viewModel = UsuarioViewModel()
    private var llamadasAlServidor = 0

    private fun mostrarRegistro(respuesta: ResultadoUsuario) {
        reglaCompose.setContent {
            AppMM_grupo5Theme {
                RegistroScreen(
                    viewModel = viewModel,
                    onRegistroExitoso = {},
                    onVolver = {},
                    onRegistrar = { alResponder ->
                        llamadasAlServidor++
                        alResponder(respuesta)
                    }
                )
            }
        }
    }

    private fun escribir(etiqueta: String, texto: String) {
        reglaCompose.onNode(hasText(etiqueta) and hasSetTextAction()).performScrollTo().performTextInput(texto)
    }

    private fun tocar(texto: String) {
        reglaCompose.onNode(hasText(texto) and hasClickAction()).performScrollTo().performClick()
    }

    private fun llenarSinRol() {
        escribir("Tu nombre", "Tomás Fuentes")
        escribir("Correo electrónico", "tomas@negocio.cl")
        escribir("Celular", "912345678")
        escribir("Clave", "clave1234")
        escribir("Confirma tu clave", "clave1234")
        reglaCompose.onNodeWithText("Acepto los términos y la política de privacidad").performScrollTo().performClick()
    }

    @Test
    fun sin_elegir_rol_muestra_el_error_y_no_llama_al_servidor() {
        mostrarRegistro(ResultadoUsuario.CorreoRepetido)
        llenarSinRol()

        tocar("Crear cuenta")

        reglaCompose.onNodeWithText("• Elige un rol").assertIsDisplayed()
        assertEquals(0, llamadasAlServidor)
    }

    @Test
    fun elegir_un_rol_lo_marca_y_permite_crear_la_cuenta() {
        mostrarRegistro(ResultadoUsuario.Exito(Chef(5, "Tomás Fuentes", "tomas@negocio.cl", "912345678")))
        llenarSinRol()

        tocar("Chef")
        reglaCompose.onNode(hasText("Chef") and hasClickAction()).assertIsSelected()
        tocar("Crear cuenta")

        assertEquals(Rol.CHEF, viewModel.registro.value.rol)
        assertEquals(1, llamadasAlServidor)
        reglaCompose.onNodeWithText("Cuenta creada correctamente").assertExists()
    }

    @Test
    fun correo_ya_registrado_muestra_el_aviso_en_el_formulario() {
        mostrarRegistro(ResultadoUsuario.CorreoRepetido)
        llenarSinRol()
        tocar("Ventas")

        tocar("Crear cuenta")

        reglaCompose.onNodeWithText("Este correo ya está registrado").performScrollTo().assertIsDisplayed()
    }
}
