package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Implementación real contra Firebase Firestore.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseLugarInteresRepo : LugarInteresRepo {

    override suspend fun darAltaLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD: implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun listarLugares(): List<LugarInteres> {
        // TODO ATDD: implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD: implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD: implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
