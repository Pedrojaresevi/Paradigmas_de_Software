package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Coordenadas

/**
 * Contrato de geocodificación: resuelve un topónimo (texto libre) a
 * coordenadas geográficas. Permite intercambiar la implementación real (API
 * de geocoding) por un doble en memoria en las pruebas de aceptación
 * (patrón Repository).
 *
 * Devuelve null cuando el topónimo no corresponde a ninguna ubicación real.
 */
interface GeocodificadorRepo {
    suspend fun geocodificar(toponimo: String): Coordenadas?
}
