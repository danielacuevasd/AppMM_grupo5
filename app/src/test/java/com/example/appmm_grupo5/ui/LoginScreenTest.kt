package com.example.appmm_grupo5.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.appmm_grupo5.model.Cliente
import com.example.appmm_grupo5.repository.FallaRed
import com.example.appmm_grupo5.repository.ResultadoUsuario
import com.example.appmm_grupo5.ui.screens.LoginScreen
import com.example.appmm_grupo5.ui.theme.AppMM_grupo5Theme
import com.example.appmm_grupo5.viewmodel.UsuarioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LoginScreenTest {

    @get:Rule
    val reglaCompose = createComposeRule()

    private var llamadasAlServidor = 0
    private var entro = false

    private fun mostrarLogin(respuesta: ResultadoUsuario) {
        reglaCompose.setContent {
            AppMM_grupo5Theme {
                LoginScreen(
                    viewModel = UsuarioViewModel(),
                    onLoginExitoso = { entro = true },
                    onIrARegistro = {},
                    onIngresar = { alResponder ->
                        llamadasAlServidor++
                        alResponder(respuesta)
                    }
                )
            }
        }
    }

    private fun escribir(etiqueta: String, texto: String) {
        reglaCompose.onNode(hasText(etiqueta) and hasSetTextAction()).performTextInput(texto)
    }

    private fun presionarIngresar() {
        reglaCompose.onNode(hasText("Ingresar") and hasClickAction()).performClick()
    }

    @Test
    fun ingresar_con_campos_vacios_muestra_los_errores_y_no_llama_al_servidor() {
        mostrarLogin(ResultadoUsuario.Exito(Cliente(1, "Camila", "camila@negocio.cl", "+56912345678")))

        presionarIngresar()

        reglaCompose.onNodeWithText("Revisa el formulario").assertIsDisplayed()
        reglaCompose.onNodeWithText("• El correo es obligatorio").assertIsDisplayed()
        reglaCompose.onNodeWithText("• Ingresa tu clave").assertIsDisplayed()
        assertEquals(0, llamadasAlServidor)
        assertFalse(entro)
    }

    @Test
    fun correo_mal_escrito_muestra_el_error_bajo_el_campo() {
        mostrarLogin(ResultadoUsuario.Exito(Cliente(1, "Camila", "camila@negocio.cl", "+56912345678")))

        escribir("Correo", "camila-sin-arroba")

        reglaCompose.onNodeWithText("Ingresa un correo válido", substring = true).assertExists()
    }

    @Test
    fun datos_validos_llaman_al_servidor_y_entran_a_la_app() {
        mostrarLogin(ResultadoUsuario.Exito(Cliente(1, "Camila", "camila@negocio.cl", "+56912345678")))

        escribir("Correo", "camila@negocio.cl")
        escribir("Clave", "clave1234")
        presionarIngresar()

        assertEquals(1, llamadasAlServidor)
        assertTrue(entro)
    }

    @Test
    fun clave_incorrecta_muestra_el_mensaje_del_servidor() {
        mostrarLogin(ResultadoUsuario.CredencialesIncorrectas)

        escribir("Correo", "camila@negocio.cl")
        escribir("Clave", "otraClave99")
        presionarIngresar()

        reglaCompose.onNodeWithText("Correo o clave incorrectos").assertIsDisplayed()
        assertFalse(entro)
    }

    @Test
    fun servidor_lento_muestra_el_mensaje_de_tiempo_agotado() {
        mostrarLogin(ResultadoUsuario.ErrorRed(FallaRed.TiempoAgotado))

        escribir("Correo", "camila@negocio.cl")
        escribir("Clave", "clave1234")
        presionarIngresar()

        reglaCompose.onNodeWithText("ms-usuarios tardó demasiado en responder. Intenta de nuevo").assertIsDisplayed()
    }
}
