package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.CuentaRepo

class CuentaServicio(
    private val cuentaRepo: CuentaRepo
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
