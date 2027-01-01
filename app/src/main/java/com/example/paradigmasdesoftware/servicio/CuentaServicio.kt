package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.CuentaRepo
import com.example.paradigmasdesoftware.repositorio.VehiculoRepo

/**
 * SUT (System Under Test) de la HU04: eliminación de cuenta de usuario.
 *
 * Comprueba el estado real de la sesión a través de [AutenticacionRepo],
 * verifica la confirmación explícita y la propiedad de la cuenta, elimina
 * la cuenta y únicamente los vehículos asociados a ese email usando
 * [VehiculoRepo], y cierra la sesión activa.
 */
class CuentaServicio(
    private val cuentaRepo: CuentaRepo,
    private val autenticacionRepo: AutenticacionRepo,
    private val vehiculoRepo: VehiculoRepo
) {
    suspend fun eliminarCuenta(email: String, confirmacion: Boolean): Boolean {
        // 1. HU04-E03: comprobar que existe sesión activa real
        val usuarioActual = autenticacionRepo.obtenerUsuarioActual()
        if (!autenticacionRepo.haySesionActiva() || usuarioActual == null) {
            throw SessionNotActiveException()
        }

        // 2. HU04-E02: comprobar confirmación explícita del usuario
        if (!confirmacion) {
            throw OperationCancelledException()
        }

        // 3. HU04-E04: comprobar propiedad de la cuenta (nadie puede borrar otra cuenta)
        val emailLimpio = email.trim()
        if (!usuarioActual.email.equals(emailLimpio, ignoreCase = true)) {
            throw NotAccountOwnerException()
        }

        // 4. HU04-E01: eliminar la cuenta, solo los vehículos de este usuario y cerrar sesión
        val eliminada = cuentaRepo.eliminarCuenta(emailLimpio)
        if (eliminada) {
            val vehiculosPropios = vehiculoRepo
                .listarVehiculos()
                .filter { it.emailUsuario.equals(emailLimpio, ignoreCase = true) }

            for (vehiculo in vehiculosPropios) {
                vehiculoRepo.eliminarVehiculo(vehiculo)
            }

            autenticacionRepo.cerrarSesion()
        }
        return eliminada
    }

    suspend fun obtenerUsuarioActual(): Usuario? = autenticacionRepo.obtenerUsuarioActual()
}