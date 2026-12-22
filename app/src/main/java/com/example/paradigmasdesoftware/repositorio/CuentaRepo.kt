package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato de persistencia de cuentas de usuario (patrón Repository).
 * Solo operaciones de persistencia y consultas: el estado de sesión se
 * consulta en [AutenticacionRepo], que es el que lo gestiona.
 */
interface CuentaRepo {
    suspend fun eliminarCuenta(email: String): Boolean
    suspend fun modificarDatos(emailActual: String, nuevoEmail: String): Boolean

    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean
}
