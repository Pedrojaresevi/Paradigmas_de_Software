package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Implementación real contra Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseRutaRepo : RutaRepo {
    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarVehiculoPorDefecto(vehiculo: Vehiculo): Boolean {
        // TODO ATDD (HU27): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarVehiculoPorDefecto(): Vehiculo? {
        // TODO ATDD (HU27): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarModoMovilidadPorDefecto(modo: String): Boolean {
        // TODO ATDD (HU27): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarModoMovilidadPorDefecto(): String? {
        // TODO ATDD (HU27): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarTipoRutaPorDefecto(tipo: String): Boolean {
        // TODO ATDD (HU28): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarTipoRutaPorDefecto(): String? {
        // TODO ATDD (HU28): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarRuta(rutaGuardada: RutaGuardada): Boolean {
        // TODO ATDD (HU22): implementar escribiendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarRutasGuardadas(): List<RutaGuardada> {
        // TODO ATDD (HU23): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun eliminarRuta(nombre: String): Boolean {
        // TODO ATDD (HU24): implementar borrando en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarRuta(nombre: String): RutaGuardada? {
        // TODO ATDD (HU25): implementar leyendo Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
