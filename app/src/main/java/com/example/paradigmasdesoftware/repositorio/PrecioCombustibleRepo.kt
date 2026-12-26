package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato con la API externa de precios de combustible (precios de las
 * gasolineras españolas). Permite intercambiar la implementación real por un
 * doble en memoria en las pruebas de aceptación (patrón Repository).
 *
 * Devuelve null cuando la API de precios no responde (HU19-E02); la
 * validación de sesión y de datos es responsabilidad del servicio (SUT).
 */
interface PrecioCombustibleRepo {
    /** Precio actual del combustible en €/litro; null si la API no responde (HU19). */
    suspend fun consultarPrecioCombustible(): Double?
}
