package com.example.appmm_grupo5.model

// Tamaños de letra que el usuario puede elegir. El factor se multiplica sobre el tamaño
// de letra que ya tiene el teléfono.
enum class EscalaTexto(val factor: Float, val etiqueta: String) {
    NORMAL(1.0f, "Normal"),
    GRANDE(1.15f, "Grande"),
    MUY_GRANDE(1.3f, "Muy grande");

    companion object {
        // Si el valor guardado no existe o es inválido, se usa el tamaño normal
        fun desde(nombre: String?): EscalaTexto =
            values().firstOrNull { it.name == nombre } ?: NORMAL

        fun desdeEtiqueta(etiqueta: String): EscalaTexto =
            values().firstOrNull { it.etiqueta == etiqueta } ?: NORMAL
    }
}

// Ajustes de accesibilidad de este teléfono (no dependen del usuario que inicia sesión)
data class AjustesAccesibilidad(
    val escalaTexto: EscalaTexto = EscalaTexto.NORMAL,
    val altoContraste: Boolean = false
) {
    // Tamaño de letra final: el del sistema por el elegido, con un tope para no romper las pantallas
    fun fontScaleFinal(escalaDelSistema: Float): Float =
        (escalaDelSistema * escalaTexto.factor).coerceAtMost(LIMITE_FONT_SCALE)

    companion object {
        const val LIMITE_FONT_SCALE = 2.0f
    }
}