package com.example.appmm_grupo5.model

// Los tres pasos de la pantalla de recuperación de clave
enum class PasoRecuperacion { PEDIR_CODIGO, NUEVA_CLAVE, LISTO }

// Errores de cada campo: null significa que el campo está bien
data class RecuperarErrores(
    val correo: String? = null,
    val codigo: String? = null,
    val clave: String? = null,
    val confirmarClave: String? = null
) {
    fun mensajes(): List<String> = listOfNotNull(correo, codigo, clave, confirmarClave)

    fun hayErrores(): Boolean = mensajes().isNotEmpty()
}

// Estado completo de la pantalla: en qué paso va, lo que escribió el usuario y sus errores
data class RecuperarClaveUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.PEDIR_CODIGO,
    val correo: String = "",
    val codigo: String = "",
    val clave: String = "",
    val confirmarClave: String = "",
    val codigoDemo: String? = null,
    val cargando: Boolean = false,
    val errores: RecuperarErrores = RecuperarErrores()
)