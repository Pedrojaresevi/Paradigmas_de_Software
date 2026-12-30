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

    override suspend fun guardarVehiculoPorDefecto(emailUsuario: String, vehiculo: Vehiculo): Boolean {
        // TODO ATDD (HU27): implementar escribiendo Firestore BAJO EL EMAIL DEL USUARIO
        // en mini-iteraciones (cada cuenta tiene su propia preferencia)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarVehiculoPorDefecto(emailUsuario: String): Vehiculo? {
        // TODO ATDD (HU27): implementar leyendo Firestore DEL USUARIO indicado en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarModoMovilidadPorDefecto(emailUsuario: String, modo: String): Boolean {
        // TODO ATDD (HU27): implementar escribiendo Firestore BAJO EL EMAIL DEL USUARIO
        // en mini-iteraciones (cada cuenta tiene su propia preferencia)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarModoMovilidadPorDefecto(emailUsuario: String): String? {
        // TODO ATDD (HU27): implementar leyendo Firestore DEL USUARIO indicado en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarTipoRutaPorDefecto(emailUsuario: String, tipo: String): Boolean {
        // TODO ATDD (HU28): implementar escribiendo Firestore BAJO EL EMAIL DEL USUARIO
        // en mini-iteraciones (cada cuenta tiene su propia preferencia)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarTipoRutaPorDefecto(emailUsuario: String): String? {
        // TODO ATDD (HU28): implementar leyendo Firestore DEL USUARIO indicado en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun limpiarPreferencias(emailUsuario: String) {
        // TODO ATDD (HU04/HU05): implementar borrando las preferencias de ESTE
        // usuario en Firestore (vehículo, modo de transporte y tipo de ruta)
        // en mini-iteraciones; las de otra cuenta jamás se tocan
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

    override suspend fun eliminarRuta(emailUsuario: String, nombre: String): Boolean {
        // TODO ATDD (HU24): implementar borrando SOLO las rutas de ESTE
        // usuario en Firestore en mini-iteraciones (nunca por nombre suelto:
        // una homónima de otra cuenta jamás se toca)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun consultarRuta(emailUsuario: String, nombre: String): RutaGuardada? {
        // TODO ATDD (HU25): implementando leyendo SOLO las rutas de ESTE
        // usuario en Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
