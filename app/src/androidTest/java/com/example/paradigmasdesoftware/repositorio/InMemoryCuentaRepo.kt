package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [CuentaRepo] para ejecutar las pruebas de aceptación
 * de HU04 de forma aislada de Firebase (patrón Repository).
 */
class InMemoryCuentaRepo : CuentaRepo {

    /** Cuentas de usuario: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Estado real de la conexión. */
    var conexionDisponible = true

    override suspend fun eliminarCuenta(email: String): Boolean {
        return usuarios.remove(email) != null
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}