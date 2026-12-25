package com.example.paradigmasdesoftware.repositorio

/**
 * Doble en memoria de [RutaRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * El cálculo del precio no es persistencia, por lo que este repositorio solo
 * expone el estado de conexión real que consulta el servicio.
 */
class InMemoryRutaRepo : RutaRepo {

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
