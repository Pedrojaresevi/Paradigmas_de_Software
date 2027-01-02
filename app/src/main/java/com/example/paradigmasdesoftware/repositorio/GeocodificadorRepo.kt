package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Coordenadas

/**
 * Resultado enriquecido de una consulta de geocodificación (nombre, ubicación,
 * tipo/descripción y coordenadas) usado para mostrar alternativas reales en UI.
 */
data class ResultadoGeocodificacion(
    val nombre: String,
    val ubicacion: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)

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

    /**
     * Busca hasta [limite] ubicaciones candidatas que coincidan o se parezcan
     * a [consulta], aplicando opcionalmente filtrado estricto por [provincia]
     * y [municipio]. Por defecto delega en [geocodificar] para mantener
     * compatibilidad con dobles en memoria de pruebas.
     */
    suspend fun buscarAlternativas(
        consulta: String,
        limite: Int = 8,
        provincia: String = "",
        municipio: String = ""
    ): List<ResultadoGeocodificacion> {
        val coords = geocodificar(consulta) ?: return emptyList()
        return listOf(
            ResultadoGeocodificacion(
                nombre = consulta.trim(),
                ubicacion = listOf(municipio, provincia).filter { it.isNotBlank() }.joinToString(", "),
                descripcion = "Ubicación encontrada",
                latitud = coords.latitud,
                longitud = coords.longitud
            )
        )
    }
}
