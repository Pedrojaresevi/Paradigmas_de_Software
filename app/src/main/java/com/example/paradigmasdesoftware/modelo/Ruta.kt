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
    val duracionMinutos: Double,
    /**
     * Puntos que dibujan el trayecto completo en el mapa (HU18 y HU25):
     * es el "trazado" que se pide visualizar. NO se guarda el coste ni las
     * calorías: esos se calculan bajo demanda cuando el usuario los pide,
     * porque el precio de la gasolina y el esfuerzo cambian con el tiempo.
     */
    val trazado: List<Coordenadas> = emptyList()
)
