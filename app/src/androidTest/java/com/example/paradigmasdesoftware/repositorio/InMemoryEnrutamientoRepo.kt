package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta

/**
 * Doble en memoria de [EnrutamientoRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de la API de enrutamiento (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la conexión y la
 * posibilidad física de la ruta, y el THEN verifique el resultado.
 */
class InMemoryEnrutamientoRepo : EnrutamientoRepo {

    /** Estado real de la conexión con la API de enrutamiento (HU18-E05). */
    var conexionDisponible = true

    /** Si es físicamente posible unir los puntos con el modo elegido (HU18-E04). */
    var rutaPosible = true

    override suspend fun calcularRuta(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): Ruta? {
        // Trayecto irrealizable: la API no devuelve ruta
        if (!rutaPosible) return null
        // Simula la respuesta de la API con distancia y duración fijas
        return Ruta(
            origen = origen.nombre,
            destino = destino.nombre,
            metodoMovilidad = metodoMovilidad,
            distanciaKm = 12.4,
            duracionMinutos = 18.0
        )
    }

    override suspend fun calcularRutaOptimizada(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String,
        criterio: String
    ): Ruta? {
        // Trayecto irrealizable: la API no devuelve ruta
        if (!rutaPosible) return null
        // Simula la respuesta de la API honrando el criterio seleccionado:
        // "rapida" -> menor duración, "corta" -> menor distancia
        return when (criterio) {
            "rapida" -> Ruta(
                origen = origen.nombre,
                destino = destino.nombre,
                metodoMovilidad = metodoMovilidad,
                distanciaKm = 12.4,
                duracionMinutos = 15.0
            )
            "corta" -> Ruta(
                origen = origen.nombre,
                destino = destino.nombre,
                metodoMovilidad = metodoMovilidad,
                distanciaKm = 9.8,
                duracionMinutos = 18.0
            )
            else -> Ruta(
                origen = origen.nombre,
                destino = destino.nombre,
                metodoMovilidad = metodoMovilidad,
                distanciaKm = 12.4,
                duracionMinutos = 18.0
            )
        }
    }

    override suspend fun calcularRutasAlternativas(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): List<Ruta> {
        // Sin ruta posible: la API no devuelve alternativas
        if (!rutaPosible) return emptyList()
        // Simula dos alternativas reales de la API: una más rápida y otra
        // más corta (esta última cuesta menos en combustible)
        return listOf(
            Ruta(
                origen = origen.nombre,
                destino = destino.nombre,
                metodoMovilidad = metodoMovilidad,
                distanciaKm = 12.4,
                duracionMinutos = 18.0
            ),
            Ruta(
                origen = origen.nombre,
                destino = destino.nombre,
                metodoMovilidad = metodoMovilidad,
                distanciaKm = 9.8,
                duracionMinutos = 22.0
            )
        )
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
