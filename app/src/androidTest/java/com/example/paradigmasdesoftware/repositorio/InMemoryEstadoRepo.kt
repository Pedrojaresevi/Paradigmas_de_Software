package com.example.paradigmasdesoftware.repositorio

/**
 * Doble en memoria de [EstadoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase y del almacenamiento del dispositivo (patrón
 * Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la existencia de estado
 * previo, el almacenamiento local y la conexión, y el THEN verifique que la
 * restauración se produjo o que un error la impidió.
 */
class InMemoryEstadoRepo : EstadoRepo {

    /** Estado real: existe estado previo guardado de una sesión anterior. */
    var estadoPrevioGuardado = true

    /** Estado real: el almacenamiento local del dispositivo funciona. */
    var almacenamientoLocalFuncional = true

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Resultado de la última operación: si el estado llegó a restaurarse. */
    var estadoRestaurado = false

    override suspend fun hayEstadoPrevio(): Boolean = estadoPrevioGuardado

    override suspend fun almacenamientoLocalDisponible(): Boolean = almacenamientoLocalFuncional

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun restaurarEstado(): Boolean {
        estadoRestaurado = true
        return true
    }
}
