package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.model.Contenido
import com.example.appmm_grupo5.model.Rol
import com.example.appmm_grupo5.network.CatalogoApi
import com.example.appmm_grupo5.network.ContenidoRequest
import com.example.appmm_grupo5.network.ContenidoResponse
import com.example.appmm_grupo5.network.FavoritoRequest
import retrofit2.Response

sealed class ResultadoCatalogo<out T> {
    data class Exito<out T>(val datos: T) : ResultadoCatalogo<T>()
    object NoEncontrado : ResultadoCatalogo<Nothing>()
    data class ErrorRed(val falla: FallaRed = FallaRed.SinConexion) : ResultadoCatalogo<Nothing>()
    object ErrorServidor : ResultadoCatalogo<Nothing>()
}

fun ResultadoCatalogo<*>.mensajeError(): String? = when (this) {
    is ResultadoCatalogo.Exito -> null
    ResultadoCatalogo.NoEncontrado -> "No se encontró el contenido"
    is ResultadoCatalogo.ErrorRed -> falla.mensaje("ms-catalogo")
    ResultadoCatalogo.ErrorServidor -> "El servidor tuvo un problema. Intenta de nuevo"
}

class ContenidoRepository(private val api: CatalogoApi) {

    suspend fun filtrar(tipo: String? = null, categoria: String? = null): ResultadoCatalogo<List<Contenido>> =
        llamar({ api.listar(tipo, categoria) }) { lista -> lista.map { it.aContenido() } }

    suspend fun buscarPorId(id: Long): ResultadoCatalogo<Contenido> =
        llamar({ api.obtener(id) }) { it.aContenido() }

    suspend fun favoritos(usuarioId: Long): ResultadoCatalogo<List<Contenido>> =
        llamar({ api.favoritosDeUsuario(usuarioId) }) { lista -> lista.map { it.aContenido() } }

    suspend fun cambiarFavorito(usuarioId: Long, contenidoId: Long, marcar: Boolean): ResultadoCatalogo<Unit> =
        if (marcar) {
            llamar({ api.agregarFavorito(FavoritoRequest(usuarioId, contenidoId)) }) { }
        } else {
            llamarSinCuerpo { api.quitarFavorito(usuarioId, contenidoId) }
        }

    // Panel del equipo: el rol viaja en la cabecera X-Rol. Un 403 llega como ErrorRed(Http(403)).
    suspend fun crear(rol: Rol, contenido: Contenido): ResultadoCatalogo<Contenido> =
        escribir({ api.crear(rol.name, contenido.aRequest()) }) { it.aContenido() }

    suspend fun actualizar(rol: Rol, id: Long, contenido: Contenido): ResultadoCatalogo<Contenido> =
        escribir({ api.actualizar(rol.name, id, contenido.aRequest()) }) { it.aContenido() }

    suspend fun eliminar(rol: Rol, id: Long): ResultadoCatalogo<Unit> =
        conManejoDeErrores({ ResultadoCatalogo.ErrorRed(it) }) {
            val respuesta = api.eliminar(rol.name, id)
            if (respuesta.isSuccessful) ResultadoCatalogo.Exito(Unit) else falloDeEscritura(respuesta.code())
        }

    private suspend fun <R, T> llamar(
        bloque: suspend () -> Response<R>,
        convertir: (R) -> T
    ): ResultadoCatalogo<T> =
        conManejoDeErrores({ ResultadoCatalogo.ErrorRed(it) }) {
            val respuesta = bloque()
            val cuerpo = respuesta.body()
            when {
                respuesta.isSuccessful && cuerpo != null -> ResultadoCatalogo.Exito(convertir(cuerpo))
                respuesta.code() == 404 -> ResultadoCatalogo.NoEncontrado
                else -> ResultadoCatalogo.ErrorServidor
            }
        }

    private suspend fun llamarSinCuerpo(bloque: suspend () -> Response<Unit>): ResultadoCatalogo<Unit> =
        conManejoDeErrores({ ResultadoCatalogo.ErrorRed(it) }) {
            val respuesta = bloque()
            when {
                respuesta.isSuccessful -> ResultadoCatalogo.Exito(Unit)
                respuesta.code() == 404 -> ResultadoCatalogo.Exito(Unit)
                else -> ResultadoCatalogo.ErrorServidor
            }
        }

    // Igual que llamar, pero distingue 400 (datos inválidos) y 403 (rol sin permiso)
    private suspend fun <R, T> escribir(
        bloque: suspend () -> Response<R>,
        convertir: (R) -> T
    ): ResultadoCatalogo<T> =
        conManejoDeErrores({ ResultadoCatalogo.ErrorRed(it) }) {
            val respuesta = bloque()
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) {
                ResultadoCatalogo.Exito(convertir(cuerpo))
            } else {
                falloDeEscritura(respuesta.code())
            }
        }

    private fun falloDeEscritura(codigo: Int): ResultadoCatalogo<Nothing> = when (codigo) {
        404 -> ResultadoCatalogo.NoEncontrado
        400, 403 -> ResultadoCatalogo.ErrorRed(FallaRed.Http(codigo))
        else -> ResultadoCatalogo.ErrorServidor
    }

    private fun ContenidoResponse.aContenido() =
        Contenido(id, tipo, titulo, categoria, descripcion, duracionMinutos, nivel)

    private fun Contenido.aRequest() =
        ContenidoRequest(tipo, titulo, categoria, descripcion, duracionMinutos, nivel)
}