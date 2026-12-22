package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.VehiculoRepo

/**
 * SUT (System Under Test) de las HU13–HU16: gestión de vehículos.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * Recibe los repositorios de los que depende (patrón Repository): comprueba el
 * estado REAL de la sesión a través de [AutenticacionRepo] y la conexión a la
 * BBDD a través de [VehiculoRepo] — nunca a través de booleanos del cliente.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class VehiculoServicio(
    private val vehiculoRepo: VehiculoRepo,
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio valida internamente los atributos del vehículo, la sesión
        //   y la conexión (nunca se reciben como booleanos de control)
        //   HU13-E04 → SessionNotActiveException
        //   HU13-E03 → InvalidVehicleDataException
        //   HU13-E02 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarVehiculos(): List<Vehiculo> {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio comprueba internamente la conexión a la BBDD
        //   HU14-E03 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio comprueba internamente sesión y conexión
        //   HU15-E03 → SessionNotActiveException
        //   HU15-E02 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio valida internamente los atributos del vehículo y la conexión
        //   HU16-E02 → InvalidVehicleDataException
        //   HU16-E03 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
