package com.example.appmm_grupo5.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmm_grupo5.data.AjustesDataStore
import com.example.appmm_grupo5.model.AjustesAccesibilidad
import com.example.appmm_grupo5.model.EscalaTexto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estado de los ajustes de accesibilidad. Lo que se guarda en DataStore vuelve a este estado,
// así el tema de toda la app se actualiza solo.
class AccesibilidadViewModel @JvmOverloads constructor(
    application: Application,
    private val almacen: AjustesDataStore = AjustesDataStore(application)
) : AndroidViewModel(application) {

    private val _ajustes = MutableStateFlow(AjustesAccesibilidad())
    val ajustes: StateFlow<AjustesAccesibilidad> = _ajustes

    init {
        viewModelScope.launch {
            almacen.obtener().collect { _ajustes.value = it }
        }
    }

    fun cambiarEscala(escala: EscalaTexto) {
        viewModelScope.launch { almacen.guardarEscala(escala) }
    }

    fun cambiarAltoContraste(activo: Boolean) {
        viewModelScope.launch { almacen.guardarAltoContraste(activo) }
    }

    fun restablecer() {
        viewModelScope.launch {
            almacen.guardarEscala(EscalaTexto.NORMAL)
            almacen.guardarAltoContraste(false)
        }
    }
}