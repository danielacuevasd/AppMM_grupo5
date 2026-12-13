package com.example.appmm_grupo5.model

sealed class Usuario {
    abstract val id: Long
    abstract val nombre: String
    abstract val correo: String
    abstract val telefono: String
    abstract val rol: Rol

    open fun puedeCrearContenido(): Boolean = false
    open fun puedeEditarContenido(): Boolean = false
    open fun puedeEliminarContenido(): Boolean = false
    open fun puedeVerSegmentacion(): Boolean = false

    abstract fun descripcionPermisos(): String

    fun puedeGestionarContenido(): Boolean =
        puedeCrearContenido() || puedeEditarContenido() || puedeEliminarContenido()

    companion object {
        fun crear(id: Long, nombre: String, correo: String, telefono: String, rol: Rol): Usuario =
            when (rol) {
                Rol.CLIENTE -> Cliente(id, nombre, correo, telefono)
                Rol.CHEF -> Chef(id, nombre, correo, telefono)
                Rol.MARKETING -> Marketing(id, nombre, correo, telefono)
                Rol.VENTAS -> Ventas(id, nombre, correo, telefono)
            }
    }
}

data class Cliente(
    override val id: Long,
    override val nombre: String,
    override val correo: String,
    override val telefono: String
) : Usuario() {
    override val rol = Rol.CLIENTE

    override fun descripcionPermisos() = "Explora el catálogo y guarda tus favoritos"
}

data class Chef(
    override val id: Long,
    override val nombre: String,
    override val correo: String,
    override val telefono: String
) : Usuario() {
    override val rol = Rol.CHEF

    override fun puedeCrearContenido() = true
    override fun puedeEditarContenido() = true

    override fun descripcionPermisos() = "Crea y edita recetas, cursos y videos"
}

data class Marketing(
    override val id: Long,
    override val nombre: String,
    override val correo: String,
    override val telefono: String
) : Usuario() {
    override val rol = Rol.MARKETING

    override fun puedeCrearContenido() = true
    override fun puedeEditarContenido() = true
    override fun puedeEliminarContenido() = true

    override fun descripcionPermisos() = "Crea, edita y elimina el contenido del catálogo"
}

data class Ventas(
    override val id: Long,
    override val nombre: String,
    override val correo: String,
    override val telefono: String
) : Usuario() {
    override val rol = Rol.VENTAS

    override fun puedeVerSegmentacion() = true

    override fun descripcionPermisos() = "Consulta la lista de usuarios filtrados por rol"
}
