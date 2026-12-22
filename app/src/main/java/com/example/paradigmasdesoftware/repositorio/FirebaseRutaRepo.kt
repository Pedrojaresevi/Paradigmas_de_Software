package com.example.paradigmasdesoftware.repositorio

/**
 * Implementación real contra Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 *
 * Nota: el cálculo del precio de la ruta no vive en el repositorio (no es una
 * operación de persistencia), sino en el servicio de negocio.
 */
class FirebaseRutaRepo : RutaRepo {
    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
