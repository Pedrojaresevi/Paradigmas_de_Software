package com.example.paradigmasdesoftware.repositorio

/**
 * Implementación real contra Firebase de los favoritos del usuario.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseFavoritoRepo : FavoritoRepo {

    override suspend fun marcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU26): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun desmarcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29): implementar borrando en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun esFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
