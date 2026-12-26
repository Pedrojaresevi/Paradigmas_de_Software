package com.example.paradigmasdesoftware.repositorio

/**
 * Doble en memoria de [PrecioCombustibleRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de la API de precios (patrón Repository).
 *
 * Expone su estado para que el GIVEN prepare la disponibilidad de la API y
 * el THEN verifique cuántas consultas se realizaron.
 */
class InMemoryPrecioCombustibleRepo : PrecioCombustibleRepo {

    /** Precio devuelto por la API (€/litro); null cuando la API no responde (HU19-E02). */
    var precioDisponible: Double? = 1.45

    /** Número de consultas realizadas a la API (las verifica el THEN). */
    var consultas = 0

    override suspend fun consultarPrecioCombustible(): Double? {
        consultas++
        return precioDisponible
    }
}
