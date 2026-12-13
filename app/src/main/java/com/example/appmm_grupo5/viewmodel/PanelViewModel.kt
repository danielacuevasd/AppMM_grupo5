package com.example.appmm_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmm_grupo5.model.Contenido
import com.example.appmm_grupo5.model.FormularioContenido
import com.example.appmm_grupo5.model.ContenidoErrores
import com.example.appmm_grupo5.model.PanelUiState
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.network.CatalogoRetrofit
import com.example.appmm_grupo5.repository.ContenidoRepository
import com.example.appmm_grupo5.repository.ResultadoCatalogo
import com.example.appmm_grupo5.repository.mensajeError
import com.example.appmm_grupo5.validation.ValidadorContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Panel del equipo: Chef y Marketing crean y editan contenido; solo Marketing elimina.
// La pantalla no decide permisos: los pregunta al Usuario (polimorfismo) y el servidor los vuelve a revisar.
class PanelViewModel(
    private val repositorio: ContenidoRepository = ContenidoRepository(CatalogoRetrofit.api)
) : ViewModel() {

    private val _estado = MutableStateFlow(PanelUiState())
    val estado: StateFlow<PanelUiState> = _estado.asStateFlow()

    private var solicitante: Usuario? = null

    fun fijarSolicitante(usuario: Usuario?) {
        if (usuario == solicitante) return
        solicitante = usuario
        cargar()
    }

    fun cargar() {
        val usuario = solicitante ?: return
        if (!usuario.puedeGestionarContenido()) {
            _estado.update {
                it.copy(cargando = false, contenidos = emptyList(), errorLista = "Tu rol no tiene acceso al panel del equipo")
            }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = it.contenidos.isEmpty(), errorLista = null) }
            when (val resultado = repositorio.filtrar(null, null)) {
                is ResultadoCatalogo.Exito ->
                    _estado.update { it.copy(cargando = false, contenidos = resultado.datos) }
                else ->
                    _estado.update { it.copy(cargando = false, errorLista = resultado.mensajeError()) }
            }
        }
    }

    // --- Formulario (validación por campo mientras se escribe) ---

    fun onTipoChange(valor: String) = _estado.update {
        it.copy(formulario = it.formulario.copy(tipo = valor), errorAccion = null)
    }

    fun onTituloChange(valor: String) = _estado.update {
        it.copy(
            formulario = it.formulario.copy(titulo = valor),
            errores = it.errores.copy(titulo = ValidadorContenido.titulo(valor)),
            errorAccion = null
        )
    }

    fun onCategoriaChange(valor: String) = _estado.update {
        it.copy(
            formulario = it.formulario.copy(categoria = valor),
            errores = it.errores.copy(categoria = ValidadorContenido.categoria(valor)),
            errorAccion = null
        )
    }

    fun onDescripcionChange(valor: String) = _estado.update {
        it.copy(
            formulario = it.formulario.copy(descripcion = valor),
            errores = it.errores.copy(descripcion = ValidadorContenido.descripcion(valor)),
            errorAccion = null
        )
    }

    fun onDuracionChange(valor: String) {
        val soloDigitos = valor.filter { it.isDigit() }.take(3)
        _estado.update {
            it.copy(
                formulario = it.formulario.copy(duracion = soloDigitos),
                errores = it.errores.copy(duracion = ValidadorContenido.duracion(soloDigitos)),
                errorAccion = null
            )
        }
    }

    fun onNivelChange(valor: String) = _estado.update {
        it.copy(formulario = it.formulario.copy(nivel = valor), errorAccion = null)
    }

    // --- Crear / editar ---

    fun editar(contenido: Contenido) {
        val usuario = solicitante ?: return
        if (!usuario.puedeEditarContenido()) {
            _estado.update { it.copy(errorAccion = "Tu rol no permite editar contenidos") }
            return
        }
        _estado.update {
            it.copy(
                formulario = FormularioContenido.desde(contenido),
                errores = ContenidoErrores(),
                editandoId = contenido.id,
                errorAccion = null
            )
        }
    }

    fun cancelarEdicion() {
        _estado.update {
            it.copy(formulario = FormularioContenido(), errores = ContenidoErrores(), editandoId = null, errorAccion = null)
        }
    }

    fun guardar() {
        val usuario = solicitante ?: return
        val editando = _estado.value.editandoId
        val permitido = if (editando == null) usuario.puedeCrearContenido() else usuario.puedeEditarContenido()
        if (!permitido) {
            val accion = if (editando == null) "crear" else "editar"
            _estado.update { it.copy(errorAccion = "Tu rol no permite $accion contenidos") }
            return
        }

        val formulario = _estado.value.formulario
        val errores = ValidadorContenido.validar(formulario)
        _estado.update { it.copy(errores = errores) }
        if (errores.hayErrores) return

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, errorAccion = null) }
            val contenido = formulario.aContenido(editando ?: 0)
            val resultado = if (editando == null) {
                repositorio.crear(usuario.rol, contenido)
            } else {
                repositorio.actualizar(usuario.rol, editando, contenido)
            }
            if (resultado is ResultadoCatalogo.Exito) {
                _estado.update {
                    it.copy(
                        guardando = false,
                        formulario = FormularioContenido(),
                        errores = ContenidoErrores(),
                        editandoId = null,
                        mensaje = if (editando == null) "Contenido creado" else "Cambios guardados",
                        version = it.version + 1
                    )
                }
                cargar()
            } else {
                _estado.update { it.copy(guardando = false, errorAccion = resultado.mensajeError()) }
            }
        }
    }

    // --- Eliminar (solo Marketing, con confirmación) ---

    fun pedirEliminar(contenido: Contenido) {
        val usuario = solicitante ?: return
        if (!usuario.puedeEliminarContenido()) {
            _estado.update { it.copy(errorAccion = "Tu rol no permite eliminar contenidos") }
            return
        }
        _estado.update { it.copy(porEliminar = contenido, errorAccion = null) }
    }

    fun cancelarEliminar() {
        _estado.update { it.copy(porEliminar = null) }
    }

    fun confirmarEliminar() {
        val usuario = solicitante ?: return
        val contenido = _estado.value.porEliminar ?: return
        viewModelScope.launch {
            val resultado = repositorio.eliminar(usuario.rol, contenido.id)
            if (resultado is ResultadoCatalogo.Exito) {
                _estado.update {
                    val editabaEste = it.editandoId == contenido.id
                    it.copy(
                        porEliminar = null,
                        formulario = if (editabaEste) FormularioContenido() else it.formulario,
                        errores = if (editabaEste) ContenidoErrores() else it.errores,
                        editandoId = if (editabaEste) null else it.editandoId,
                        mensaje = "Contenido eliminado",
                        version = it.version + 1
                    )
                }
                cargar()
            } else {
                _estado.update { it.copy(porEliminar = null, errorAccion = resultado.mensajeError()) }
                cargar()
            }
        }
    }

    fun descartarMensaje() {
        _estado.update { it.copy(mensaje = null) }
    }
}