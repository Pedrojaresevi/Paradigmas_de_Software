package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato de persistencia del estado de la aplicación (patrón Repository).
 * Permite intercambiar la implementación real (almacenamiento local + Firebase)
 * por un doble en memoria en las pruebas de aceptación.
 *
 * Gestiona el estado previo de la sesión anterior (HU31): qué necesita
 * restaurarse al volver a abrir la app y con qué condiciones.
 */
interface EstadoRepo {
    /** Consulta: existe estado previo guardado de una sesión anterior (HU31). */
    suspend fun hayEstadoPrevio(): Boolean

    /** Consulta: el almacenamiento local del dispositivo responde (HU31). */
    suspend fun almacenamientoLocalDisponible(): Boolean

    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean

    /**
     * Restaura el estado previo guardado. Devuelve false si la restauración
     * no se pudo completar (HU31).
     */
    suspend fun restaurarEstado(): Boolean
}
