package com.example.appmm_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmm_grupo5.model.PasoRecuperacion
import com.example.appmm_grupo5.model.RecuperarClaveUiState
import com.example.appmm_grupo5.model.RecuperarErrores
import com.example.appmm_grupo5.network.UsuarioRetrofit
import com.example.appmm_grupo5.repository.RecuperacionRepository
import com.example.appmm_grupo5.repository.ResultadoRecuperacion
import com.example.appmm_grupo5.validation.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado de la pantalla de recuperación de clave.
// Las reglas viven en Validadores; aquí solo se decide cuándo aplicarlas y qué paso sigue.
class RecuperarClaveViewModel(
    private val repositorio: RecuperacionRepository = RecuperacionRepository(UsuarioRetrofit.api)
) : ViewModel() {

    private val _estado = MutableStateFlow(RecuperarClaveUiState())
    val estado: StateFlow<RecuperarClaveUiState> = _estado.asStateFlow()

    // Mientras se escribe se muestra el error, pero un campo vacío no se marca todavía
    private fun errorEnVivo(valor: String, error: String?): String? =
        if (valor.isEmpty()) null else error

    fun onCorreoChange(valor: String) = _estado.update {
        it.copy(correo = valor, errores = it.errores.copy(correo = errorEnVivo(valor, Validadores.correo(valor))))
    }

    fun onCodigoChange(valor: String) = _estado.update {
        it.copy(codigo = valor, errores = it.errores.copy(codigo = errorEnVivo(valor, Validadores.codigoVerificacion(valor))))
    }

    // Al cambiar la clave también se vuelve a revisar la confirmación
    fun onClaveChange(valor: String) = _estado.update {
        it.copy(
            clave = valor,
            errores = it.errores.copy(
                clave = errorEnVivo(valor, Validadores.clave(valor)),
                confirmarClave = errorEnVivo(it.confirmarClave, Validadores.confirmarClave(valor, it.confirmarClave))
            )
        )
    }

    fun onConfirmarClaveChange(valor: String) = _estado.update {
        it.copy(
            confirmarClave = valor,
            errores = it.errores.copy(confirmarClave = errorEnVivo(valor, Validadores.confirmarClave(it.clave, valor)))
        )
    }

    // Paso 1: pide el código al servidor si el correo es válido
    fun solicitarCodigo() {
        val errores = Validadores.validarSolicitudRecuperacion(_estado.value.correo)
        _estado.update { it.copy(errores = errores) }
        if (errores.hayErrores()) return

        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val resultado = repositorio.solicitarCodigo(_estado.value.correo)
            _estado.update { actual ->
                when (resultado) {
                    is ResultadoRecuperacion.CodigoGenerado -> actual.copy(
                        cargando = false,
                        paso = PasoRecuperacion.NUEVA_CLAVE,
                        codigoDemo = resultado.codigoDemo,
                        errores = RecuperarErrores()
                    )
                    ResultadoRecuperacion.CorreoNoRegistrado -> actual.copy(
                        cargando = false,
                        errores = actual.errores.copy(correo = "No existe una cuenta con ese correo")
                    )
                    is ResultadoRecuperacion.ErrorRed -> actual.copy(
                        cargando = false,
                        errores = actual.errores.copy(correo = resultado.falla.mensaje("ms-usuarios"))
                    )
                    else -> actual.copy(
                        cargando = false,
                        errores = actual.errores.copy(correo = "Ocurrió un error, intenta de nuevo")
                    )
                }
            }
        }
    }

    // Paso 2: valida el código y la clave nueva, y los envía al servidor
    fun restablecerClave() {
        val actual = _estado.value
        val errores = Validadores.validarRestablecer(actual)
        _estado.update { it.copy(errores = errores) }
        if (errores.hayErrores()) return

        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            val resultado = repositorio.restablecerClave(actual.correo, actual.codigo, actual.clave)
            _estado.update { ahora ->
                when (resultado) {
                    ResultadoRecuperacion.ClaveRestablecida -> ahora.copy(
                        cargando = false,
                        paso = PasoRecuperacion.LISTO,
                        errores = RecuperarErrores()
                    )
                    ResultadoRecuperacion.CodigoInvalido -> ahora.copy(
                        cargando = false,
                        errores = ahora.errores.copy(codigo = "El código es incorrecto o venció")
                    )
                    ResultadoRecuperacion.CorreoNoRegistrado -> ahora.copy(
                        cargando = false,
                        errores = ahora.errores.copy(codigo = "No existe una cuenta con ese correo")
                    )
                    is ResultadoRecuperacion.ErrorRed -> ahora.copy(
                        cargando = false,
                        errores = ahora.errores.copy(codigo = resultado.falla.mensaje("ms-usuarios"))
                    )
                    else -> ahora.copy(
                        cargando = false,
                        errores = ahora.errores.copy(codigo = "Ocurrió un error, intenta de nuevo")
                    )
                }
            }
        }
    }

    // Vuelve al paso 1 para cambiar el correo
    fun usarOtroCorreo() {
        _estado.value = RecuperarClaveUiState()
    }
}