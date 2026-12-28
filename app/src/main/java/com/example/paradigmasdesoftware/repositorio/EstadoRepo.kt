package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.EstadoAplicacion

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

    /** Persiste el estado actual de la aplicación: contenidos, aspecto y sesión (HU31). */
    suspend fun guardarEstado(estado: EstadoAplicacion): Boolean

    /** Consulta: devuelve el estado guardado o null si no hay nada persistido (HU31/HU32). */
    suspend fun consultarEstado(): EstadoAplicacion?

    /**
     * Restaura el estado previo guardado. Devuelve false si la restauración
     * no se pudo completar (HU31).
     */
    suspend fun restaurarEstado(): Boolean
}
