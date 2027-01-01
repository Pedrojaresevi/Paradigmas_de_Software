package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InactiveCredentialException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la HU03: cierre de sesión.
 * Verifica las reglas de negocio (sesión activa, conexión y credencial activa)
 * antes de delegar la invalidación de la sesión en [AutenticacionRepo].
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun cerrarSesion() {
        // HU03-E04: comprobar que existe una sesión activa previa
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU03-E03: comprobar conexión real con la BBDD
        if (!autenticacionRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU03-E02: comprobar que las credenciales de sesión siguen activas
        if (!autenticacionRepo.hayCredencialActiva()) {
            throw InactiveCredentialException()
        }

        // HU03-E01: invalidar la sesión activa
        autenticacionRepo.cerrarSesion()
    }

    fun obtenerUsuarioActual(): Usuario? = autenticacionRepo.obtenerUsuarioActual()
}