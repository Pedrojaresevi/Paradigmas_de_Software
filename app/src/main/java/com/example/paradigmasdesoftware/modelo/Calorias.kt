package com.example.paradigmasdesoftware.modelo

/**
 * Estimación de esfuerzo físico de una ruta a pie o en bicicleta (HU20):
 * calorías quemadas según la distancia y el método de movilidad.
 */
data class Calorias(
    val kcal: Double,
    val metodoMovilidad: String,
    val distanciaKm: Double
)
