package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Coordenadas

/**
 * Doble en memoria de [GeocodificadorRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de la API de geocoding (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare los topónimos conocidos y
 * el THEN verifique que la geocodificación resuelve solo los existentes.
 */
class InMemoryGeocodificadorRepo : GeocodificadorRepo {

    /** Topónimos geocodificados: texto -> coordenadas. */
    val toponimos = mutableMapOf<String, Coordenadas>()

    override suspend fun geocodificar(toponimo: String): Coordenadas? = toponimos[toponimo]
}
