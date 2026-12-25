package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Implementación real contra Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseVehiculoRepo : VehiculoRepo {
    override suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun listarVehiculos(): List<Vehiculo> {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarTipoCombustible(vehiculo: Vehiculo, tipoCombustible: String): Boolean {
        // TODO ATDD (HU17): implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun existeVehiculo(matricula: String): Boolean {
        // TODO ATDD (HU17): implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
