package com.example.appmm_grupo5.validation

import com.example.appmm_grupo5.model.ContenidoErrores
import com.example.appmm_grupo5.model.FormularioContenido

// Reglas del formulario del panel. Cada función devuelve null si el dato es válido o el mensaje de error.
object ValidadorContenido {

    fun titulo(valor: String): String? {
        val limpio = valor.trim()
        if (limpio.isEmpty()) return "El título es obligatorio"
        if (limpio.length < 3) return "El título debe tener al menos 3 caracteres"
        if (limpio.length > 80) return "El título no puede superar los 80 caracteres"
        return null
    }

    fun categoria(valor: String): String? =
        if (valor.isBlank()) "Elige una categoría" else null

    fun descripcion(valor: String): String? {
        val limpio = valor.trim()
        if (limpio.isEmpty()) return "La descripción es obligatoria"
        if (limpio.length < 10) return "La descripción debe tener al menos 10 caracteres"
        if (limpio.length > 500) return "La descripción no puede superar los 500 caracteres"
        return null
    }

    fun duracion(valor: String): String? {
        if (valor.isBlank()) return "La duración es obligatoria"
        val minutos = valor.toIntOrNull() ?: return "Escribe solo números"
        if (minutos < 1) return "La duración debe ser de al menos 1 minuto"
        if (minutos > 600) return "La duración no puede superar los 600 minutos"
        return null
    }

    fun validar(formulario: FormularioContenido) = ContenidoErrores(
        titulo = titulo(formulario.titulo),
        categoria = categoria(formulario.categoria),
        descripcion = descripcion(formulario.descripcion),
        duracion = duracion(formulario.duracion)
    )
}