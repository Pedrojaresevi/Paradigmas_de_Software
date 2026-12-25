package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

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

    override suspend fun consultarOrigen(): LugarInteres? {
        // TODO ATDD: implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarDestino(): LugarInteres? {
        // TODO ATDD: implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarPuntos(origen: LugarInteres, destino: LugarInteres): Boolean {
        // TODO ATDD: implementar escribiendo en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayRutaInversa(): Boolean {
        // TODO ATDD: implementar consultando la API de rutas en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
