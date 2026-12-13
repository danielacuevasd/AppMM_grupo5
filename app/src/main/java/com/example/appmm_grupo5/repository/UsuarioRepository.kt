package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.model.Usuario
import com.example.appmm_grupo5.network.ActualizarRequest
import com.example.appmm_grupo5.network.LoginRequest
import com.example.appmm_grupo5.network.RegistroRequest
import com.example.appmm_grupo5.network.UsuarioApi
import com.example.appmm_grupo5.network.UsuarioResponse
import retrofit2.Response
import java.io.IOException

// Resultado de cada operación, para que la pantalla sepa qué mensaje mostrar
sealed class ResultadoUsuario {
    data class Exito(val usuario: Usuario) : ResultadoUsuario()
    object Eliminado : ResultadoUsuario()               // 204 al borrar la cuenta
    object CorreoRepetido : ResultadoUsuario()          // 409
    object CredencialesIncorrectas : ResultadoUsuario() // 401
    object NoEncontrado : ResultadoUsuario()            // 404
    object ErrorRed : ResultadoUsuario()                // sin conexión o servidor apagado
    object ErrorServidor : ResultadoUsuario()           // cualquier otro código
}

sealed class ResultadoListaUsuarios {
    data class Exito(val usuarios: List<Usuario>) : ResultadoListaUsuarios()
    object SinPermiso : ResultadoListaUsuarios()
    object ErrorRed : ResultadoListaUsuarios()
    object ErrorServidor : ResultadoListaUsuarios()
}

// Repositorio de usuarios: habla con el microservicio ms-usuarios
class UsuarioRepository(private val api: UsuarioApi) {

    suspend fun registrar(
        nombre: String,
        correo: String,
        telefono: String,
        clave: String,
        rol: Rol = Rol.CLIENTE
    ): ResultadoUsuario =
        llamar {
            api.registrar(RegistroRequest(nombre.trim(), normalizarCorreo(correo), telefono.trim(), clave, rol.name))
        }

    suspend fun iniciarSesion(correo: String, clave: String): ResultadoUsuario =
        llamar { api.login(LoginRequest(normalizarCorreo(correo), clave)) }

    suspend fun buscarPorId(id: Long): ResultadoUsuario = llamar { api.obtener(id) }

    // La clave es opcional: si es null no se cambia
    suspend fun actualizar(id: Long, nombre: String, telefono: String, clave: String?): ResultadoUsuario =
        llamar { api.actualizar(id, ActualizarRequest(nombre.trim(), telefono.trim(), clave)) }

    suspend fun eliminar(id: Long): ResultadoUsuario =
        try {
            val respuesta = api.eliminar(id)
            when {
                respuesta.isSuccessful -> ResultadoUsuario.Eliminado
                respuesta.code() == 404 -> ResultadoUsuario.NoEncontrado
                else -> ResultadoUsuario.ErrorServidor
            }
        } catch (e: IOException) {
            ResultadoUsuario.ErrorRed
        }

    suspend fun listarPorRol(solicitante: Rol, filtro: Rol?): ResultadoListaUsuarios =
        try {
            val respuesta = api.listar(solicitante.name, filtro?.name)
            when {
                respuesta.isSuccessful ->
                    ResultadoListaUsuarios.Exito(respuesta.body().orEmpty().map { it.aUsuario() })
                respuesta.code() == 403 -> ResultadoListaUsuarios.SinPermiso
                else -> ResultadoListaUsuarios.ErrorServidor
            }
        } catch (e: IOException) {
            ResultadoListaUsuarios.ErrorRed
        }

    // Ejecuta la llamada y traduce el código HTTP a un resultado
    private suspend fun llamar(bloque: suspend () -> Response<UsuarioResponse>): ResultadoUsuario =
        try {
            val respuesta = bloque()
            when {
                respuesta.isSuccessful ->
                    respuesta.body()?.let { ResultadoUsuario.Exito(it.aUsuario()) }
                        ?: ResultadoUsuario.ErrorServidor
                respuesta.code() == 409 -> ResultadoUsuario.CorreoRepetido
                respuesta.code() == 401 -> ResultadoUsuario.CredencialesIncorrectas
                respuesta.code() == 404 -> ResultadoUsuario.NoEncontrado
                else -> ResultadoUsuario.ErrorServidor
            }
        } catch (e: IOException) {
            ResultadoUsuario.ErrorRed
        }

    private fun UsuarioResponse.aUsuario() = Usuario.crear(id, nombre, correo, telefono, Rol.desde(rol))

    private fun normalizarCorreo(correo: String): String = correo.trim().lowercase()
}