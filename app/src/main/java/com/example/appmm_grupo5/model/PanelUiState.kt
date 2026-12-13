package com.example.appmm_grupo5.model

// Niveles que puede tener un contenido
object NivelesContenido {
    val todos = listOf("Básico", "Intermedio", "Avanzado")
}

// Lo que el equipo escribe en el formulario del panel. La duración es texto porque viene de un campo.
data class FormularioContenido(
    val tipo: String = TipoContenido.RECETA,
    val titulo: String = "",
    val categoria: String = "",
    val descripcion: String = "",
    val duracion: String = "",
    val nivel: String = NivelesContenido.todos.first()
) {
    fun aContenido(id: Long = 0): Contenido = Contenido(
        id = id,
        tipo = tipo,
        titulo = titulo.trim(),
        categoria = categoria,
        descripcion = descripcion.trim(),
        duracionMinutos = duracion.toIntOrNull() ?: 0,
        nivel = nivel
    )

    companion object {
        fun desde(contenido: Contenido) = FormularioContenido(
            tipo = contenido.tipo,
            titulo = contenido.titulo,
            categoria = contenido.categoria,
            descripcion = contenido.descripcion,
            duracion = contenido.duracionMinutos.toString(),
            nivel = contenido.nivel
        )
    }
}

data class ContenidoErrores(
    val titulo: String? = null,
    val categoria: String? = null,
    val descripcion: String? = null,
    val duracion: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(titulo, categoria, descripcion, duracion).any { it != null }
}

data class PanelUiState(
    val cargando: Boolean = true,
    val contenidos: List<Contenido> = emptyList(),
    val errorLista: String? = null,
    val formulario: FormularioContenido = FormularioContenido(),
    val errores: ContenidoErrores = ContenidoErrores(),
    val editandoId: Long? = null,
    val guardando: Boolean = false,
    val porEliminar: Contenido? = null,
    val mensaje: String? = null,        // aviso de éxito (snackbar)
    val errorAccion: String? = null,    // error al crear, editar o eliminar
    val version: Int = 0                // sube con cada cambio exitoso para refrescar el catálogo
)