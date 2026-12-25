package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Contrato de persistencia de rutas (patrón Repository).
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación.
 *
 * IMPORTANTE: este repositorio solo expone consultas y la preferencia de
 * vehículo por defecto; el resto de operaciones de guardado de rutas se
 * añadirán con las historias que las requieran.
 */
interface RutaRepo {
    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean

    /** Persiste el vehículo por defecto elegido para futuros cálculos (HU27). */
    suspend fun guardarVehiculoPorDefecto(vehiculo: Vehiculo): Boolean

    /** Consulta: devuelve el vehículo por defecto o null si no hay preferencia (HU27). */
    suspend fun consultarVehiculoPorDefecto(): Vehiculo?
}
