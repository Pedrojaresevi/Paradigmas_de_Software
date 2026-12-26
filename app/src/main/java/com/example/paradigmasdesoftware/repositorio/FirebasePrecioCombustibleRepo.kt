package com.example.paradigmasdesoftware.repositorio

/**
 * Implementación real contra la API de precios de combustible.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de
 * aceptación fallen.
 */
class FirebasePrecioCombustibleRepo : PrecioCombustibleRepo {
    override suspend fun consultarPrecioCombustible(): Double? {
        // TODO ATDD (HU19): implementar llamando a la API de precios en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
