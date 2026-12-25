package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Doble en memoria de [RutaRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (puntos, conexión, sentido inverso) para que el bloque
 * GIVEN prepare la ruta y el bloque THEN verifique la inversión o que un
 * error no altera los puntos actuales.
 *
 * El cálculo del precio no es persistencia, por lo que ese método no vive aquí.
 */
class InMemoryRutaRepo : RutaRepo {

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Puntos actuales de la ruta (null si alguno no está definido). */
    var origen: LugarInteres? = null
    var destino: LugarInteres? = null

    /** Estado real de la vía en sentido inverso (ej. sentido único = false). */
    var rutaInversaDisponible = true

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun consultarOrigen(): LugarInteres? = origen

    override suspend fun consultarDestino(): LugarInteres? = destino

    override suspend fun guardarPuntos(origen: LugarInteres, destino: LugarInteres): Boolean {
        this.origen = origen
        this.destino = destino
        return true
    }

    override suspend fun hayRutaInversa(): Boolean = rutaInversaDisponible
}
