package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.TipoElemento

/**
 * Implementación real contra Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseFavoritoRepo : FavoritoRepo {
    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun esFavorito(tipo: TipoElemento, id: String): Boolean {
        // TODO ATDD: implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun desmarcarFavorito(tipo: TipoElemento, id: String): Boolean {
        // TODO ATDD: implementar escribiendo en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
