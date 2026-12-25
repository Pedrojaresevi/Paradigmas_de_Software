package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Contrato que define qué operaciones ofrece el repositorio de vehículos.
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación (patrón Repository).
 *
 * Solo operaciones de persistencia y consultas: el estado de sesión se consulta
 * en [AutenticacionRepo], que es el que lo gestiona.
 */
interface VehiculoRepo {
    suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean
    suspend fun listarVehiculos(): List<Vehiculo>
    suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean
    suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean

    /**
     * Persiste el tipo de combustible o energía seleccionado como preferencia
     * del vehículo (HU17).
     */
    suspend fun guardarTipoCombustible(vehiculo: Vehiculo, tipoCombustible: String): Boolean

    /** Consulta: el servicio comprueba que el vehículo existe (HU17). */
    suspend fun existeVehiculo(matricula: String): Boolean

    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean
}
