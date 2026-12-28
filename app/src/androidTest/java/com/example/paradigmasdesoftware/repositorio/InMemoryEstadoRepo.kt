package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.EstadoAplicacion

/**
 * Doble en memoria de [EstadoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase y del almacenamiento del dispositivo (patrón
 * Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la existencia de estado
 * previo, el almacenamiento local y la conexión, y el THEN verifique que la
 * restauración devolvió EXACTAMENTE lo que se había guardado o que un error
 * la impidió.
 */
class InMemoryEstadoRepo : EstadoRepo {

    /** Estado real: existe estado previo guardado de una sesión anterior. */
    var estadoPrevioGuardado = true

    /** Estado real: el almacenamiento local del dispositivo funciona. */
    var almacenamientoLocalFuncional = true

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Último estado que se escribió en el almacenamiento local. */
    var estadoGuardado: EstadoAplicacion? = null

    /** Estado que quedó cargado en la interfaz tras restaurar (lo verifica el THEN). */
    var estadoActual: EstadoAplicacion? = null

    /** Resultado de la última operación: si el estado llegó a restaurarse. */
    var estadoRestaurado = false

    override suspend fun hayEstadoPrevio(): Boolean = estadoPrevioGuardado

    override suspend fun almacenamientoLocalDisponible(): Boolean = almacenamientoLocalFuncional

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun guardarEstado(estado: EstadoAplicacion): Boolean {
        estadoGuardado = estado
        estadoPrevioGuardado = true
        return true
    }

    override suspend fun consultarEstado(): EstadoAplicacion? = estadoGuardado

    override suspend fun restaurarEstado(): Boolean {
        val previo = estadoGuardado ?: run {
            estadoRestaurado = false
            return false
        }
        estadoActual = previo
        estadoRestaurado = true
        return true
    }
}
