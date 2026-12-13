package com.example.appmm_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.network.UsuarioRetrofit
import com.example.appmm_grupo5.repository.ResultadoListaUsuarios
import com.example.appmm_grupo5.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VentasUiState(
    val cargando: Boolean = false,
    val usuarios: List<Usuario> = emptyList(),
    val filtro: Rol? = null,
    val error: String? = null
) {
    val conteoPorRol: Map<Rol, Int>
        get() = usuarios.groupingBy { it.rol }.eachCount()
}

class VentasViewModel(
    private val repositorio: UsuarioRepository = UsuarioRepository(UsuarioRetrofit.api)
) : ViewModel() {

    private val _estado = MutableStateFlow(VentasUiState())
    val estado: StateFlow<VentasUiState> = _estado.asStateFlow()

    private var solicitante: Usuario? = null

    fun fijarSolicitante(usuario: Usuario?) {
        if (usuario == solicitante) return
        solicitante = usuario
        cargar()
    }

    fun onFiltroChange(rol: Rol?) {
        _estado.update { it.copy(filtro = rol) }
        cargar()
    }

    fun cargar() {
        val usuario = solicitante
        if (usuario == null || !usuario.puedeVerSegmentacion()) {
            _estado.update {
                it.copy(cargando = false, usuarios = emptyList(), error = "Solo el rol Ventas puede ver esta información")
            }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            when (val resultado = repositorio.listarPorRol(usuario.rol, _estado.value.filtro)) {
                is ResultadoListaUsuarios.Exito ->
                    _estado.update { it.copy(cargando = false, usuarios = resultado.usuarios) }
                ResultadoListaUsuarios.SinPermiso ->
                    _estado.update { it.copy(cargando = false, usuarios = emptyList(), error = "Tu rol no tiene permiso para ver los usuarios") }
                ResultadoListaUsuarios.ErrorRed ->
                    _estado.update { it.copy(cargando = false, error = "No hay conexión con el servidor. Revisa que ms-usuarios esté encendido") }
                ResultadoListaUsuarios.ErrorServidor ->
                    _estado.update { it.copy(cargando = false, error = "El servidor no respondió correctamente. Intenta de nuevo") }
            }
        }
    }
}
