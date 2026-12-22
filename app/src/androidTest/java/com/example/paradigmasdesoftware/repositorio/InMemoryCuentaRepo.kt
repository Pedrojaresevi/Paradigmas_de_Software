package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.DuplicateEntityException
import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [CuentaRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare el escenario y el bloque
 * THEN verifique que un error no altera los datos de la cuenta.
 */
class InMemoryCuentaRepo : CuentaRepo {

    /** Cuentas de usuario: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun eliminarCuenta(email: String): Boolean {
        return usuarios.remove(email) != null
    }

    override suspend fun modificarDatos(emailActual: String, nuevoEmail: String): Boolean {
        if (usuarios.containsKey(nuevoEmail)) throw DuplicateEntityException()
        val usuario = usuarios.remove(emailActual) ?: return false
        usuarios[nuevoEmail] = usuario.copy(email = nuevoEmail)
        return true
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
