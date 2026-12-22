package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato de persistencia de rutas (patrón Repository).
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación.
 *
 * IMPORTANTE: el cálculo del precio NO es una operación de persistencia, por lo
 * que no vive aquí sino en el servicio de negocio (HU17). Este repositorio solo
 * expone consultas; las operaciones de guardado de rutas se añadirán con las
 * historias que las requieran.
 */
interface RutaRepo {
    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean
}
