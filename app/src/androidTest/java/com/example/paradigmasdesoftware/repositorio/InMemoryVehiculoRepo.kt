package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Doble en memoria de [VehiculoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la lista de vehículos y el
 * bloque THEN verifique que un error no la altera.
 *
 * Solo persiste: la validación de los atributos del vehículo es responsabilidad
 * del servicio (SUT), no del repositorio.
 */
class InMemoryVehiculoRepo : VehiculoRepo {

    /** Vehículos almacenados: matrícula -> vehículo. */
    val vehiculos = mutableMapOf<String, Vehiculo>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean {
        vehiculos[vehiculo.matricula] = vehiculo
        return true
    }

    override suspend fun listarVehiculos(): List<Vehiculo> = vehiculos.values.toList()

    override suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        return vehiculos.remove(vehiculo.matricula) != null
    }

    override suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean {
        vehiculos[vehiculo.matricula] = vehiculo
        return true
    }

    /** Preferencias de combustible guardadas: matrícula -> tipo de combustible. */
    val combustibles = mutableMapOf<String, String>()

    override suspend fun guardarTipoCombustible(vehiculo: Vehiculo, tipoCombustible: String): Boolean {
        combustibles[vehiculo.matricula] = tipoCombustible
        return true
    }

    override suspend fun existeVehiculo(matricula: String): Boolean = vehiculos.containsKey(matricula)

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
