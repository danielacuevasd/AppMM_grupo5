package com.example.appmm_grupo5.model

enum class Rol(val etiqueta: String) {
    CLIENTE("Cliente"),
    CHEF("Chef"),
    MARKETING("Marketing"),
    VENTAS("Ventas");

    companion object {
        fun desde(texto: String?): Rol =
            entries.firstOrNull { it.name == texto?.trim()?.uppercase() } ?: CLIENTE

        fun desdeEtiqueta(etiqueta: String): Rol? =
            entries.firstOrNull { it.etiqueta == etiqueta }
    }
}
