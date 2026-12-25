package com.example.paradigmasdesoftware.repositorio

/**
 * Implementación real contra el almacenamiento local y Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseEstadoRepo : EstadoRepo {
    override suspend fun hayEstadoPrevio(): Boolean {
        // TODO ATDD (HU31): implementar leyendo el almacenamiento local en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun almacenamientoLocalDisponible(): Boolean {
        // TODO ATDD (HU31): implementar comprobando SharedPreferences en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun restaurarEstado(): Boolean {
        // TODO ATDD (HU31): implementar restaurando el estado en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
