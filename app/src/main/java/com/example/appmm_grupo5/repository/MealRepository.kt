package com.example.appmm_grupo5.repository

import com.example.appmm_grupo5.model.Postre
import com.example.appmm_grupo5.network.MealApiService
import com.example.appmm_grupo5.network.MealDto

// Resultado de consultar la API externa
sealed class ResultadoApi<out T> {
    data class Exito<T>(val datos: T) : ResultadoApi<T>()
    object SinDatos : ResultadoApi<Nothing>()       // la API respondió "meals": null
    data class ErrorRed(val falla: FallaRed = FallaRed.SinConexion) : ResultadoApi<Nothing>()       // sin internet
}

// Repositorio de la API externa TheMealDB
class MealRepository(private val api: MealApiService) {

    suspend fun obtenerPostres(): ResultadoApi<List<Postre>> =
        conManejoDeErrores({ ResultadoApi.ErrorRed(it) }) {
            val respuesta = api.postres("Dessert")
            // meals puede venir null: se trata como lista vacía
            ResultadoApi.Exito(respuesta.meals.orEmpty().map { it.aPostre() })
        }

    suspend fun obtenerDetalle(id: String): ResultadoApi<Postre> =
        conManejoDeErrores({ ResultadoApi.ErrorRed(it) }) {
            val dto = api.detalle(id).meals?.firstOrNull()
            if (dto != null) ResultadoApi.Exito(dto.aPostre()) else ResultadoApi.SinDatos
        }

    private fun MealDto.aPostre() = Postre(
        id = idMeal,
        nombre = strMeal ?: "Sin nombre",
        imagen = strMealThumb,
        categoria = strCategory,
        area = strArea,
        instrucciones = strInstructions
    )
}