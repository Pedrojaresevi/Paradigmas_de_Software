package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Favorito

/**
 * Implementación real contra Firebase de los favoritos del usuario.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseFavoritoRepo : FavoritoRepo {

    override suspend fun marcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU26): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun desmarcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29): implementar borrando en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun esFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun listarFavoritos(emailUsuario: String): List<Favorito> {
        // TODO ATDD (HU26): implementar leyendo Firestore ordenando por fecha en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
