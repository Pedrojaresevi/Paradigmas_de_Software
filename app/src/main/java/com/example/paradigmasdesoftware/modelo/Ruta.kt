package com.example.paradigmasdesoftware.modelo

/**
 * Ruta calculada entre dos lugares de interés con un método de movilidad
 * (HU18): trayecto, distancia y duración para visualizarla en el mapa.
 */
data class Ruta(
    val origen: String,
    val destino: String,
    val metodoMovilidad: String,
    val distanciaKm: Double,
    val duracionMinutos: Double
)
