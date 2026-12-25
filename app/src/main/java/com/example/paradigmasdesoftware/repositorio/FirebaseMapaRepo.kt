package com.example.paradigmasdesoftware.repositorio

/**
 * Implementación real contra el proveedor externo de cartografía.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseMapaRepo : MapaRepo {
    override suspend fun hayDisponible(): Boolean {
        // TODO ATDD: implementar consultando la API de mapas en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
