package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta

/**
 * Contrato con la API externa de enrutamiento (cálculo de rutas entre dos
 * puntos). Permite intercambiar la implementación real (API de rutas) por un
 * doble en memoria en las pruebas de aceptación (patrón Repository).
 *
 * Devuelve null cuando la ruta es físicamente imposible para el método de
 * movilidad elegido (HU18-E04); la validación de lugares y de método es
 * responsabilidad del servicio (SUT).
 */
interface EnrutamientoRepo {
    /** Calcula la ruta entre dos lugares; null si es imposible unirlos (HU18). */
    suspend fun calcularRuta(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): Ruta?

    /** Calcula la ruta optimizada según el criterio elegido (HU21). */
    suspend fun calcularRutaOptimizada(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String,
        criterio: String
    ): Ruta?

    /** Devuelve las rutas alternativas entre dos puntos para elegir la más económica (HU21b). */
    suspend fun calcularRutasAlternativas(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): List<Ruta>

    /** Consulta: estado real de la API de enrutamiento (HU18-E05). */
    suspend fun hayConexion(): Boolean
}
