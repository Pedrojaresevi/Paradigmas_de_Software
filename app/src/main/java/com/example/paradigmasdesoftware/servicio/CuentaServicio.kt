package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.CuentaRepo

/**
 * Servicio de negocio de la cuenta de usuario (HU04 y HU05).
 *
 * Recibe los repositorios de los que depende (patrón Repository): comprueba el
 * estado REAL de la sesión a través de [AutenticacionRepo] y la conexión a la
 * BBDD a través de [CuentaRepo] — nunca a través de booleanos del cliente.
 */
class CuentaServicio(
    private val cuentaRepo: CuentaRepo,
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun eliminarCuenta(email: String, confirmacion: Boolean): Boolean {
        // TODO ATDD: implementar lógica
        // El servicio comprueba internamente el estado real de la sesión
        // HU04-E02 -> throw OperationCancelledException()
        // HU04-E03 -> throw SessionNotActiveException()
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun modificarDatos(emailActual: String, nuevoEmail: String): Boolean {
        // TODO ATDD: implementar validaciones de sesión, duplicados y llamadas al repo
        // El servicio comprueba internamente sesión y conexión (no como parámetros)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
