package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Doble en memoria de [VehiculoRepo] para ejecutar las pruebas de aceptación
 * de HU04 de forma aislada de Firebase (patrón Repository).
 */
class InMemoryVehiculoRepo : VehiculoRepo {

    /** Vehículos almacenados: matrícula -> vehículo. */
    val vehiculos = mutableMapOf<String, Vehiculo>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun listarVehiculos(): List<Vehiculo> = vehiculos.values.toList()

    override suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        return vehiculos.remove(vehiculo.matricula) != null
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}