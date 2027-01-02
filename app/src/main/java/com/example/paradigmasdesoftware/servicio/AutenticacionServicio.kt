package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InactiveCredentialException
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la iteración 1: HU01 (registro), HU02 (inicio de sesión)
 * y HU03 (cierre de sesión).
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    companion object {
        private const val MIN_LONGITUD_CONTRASENA = 6
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    suspend fun registrar(email: String, contraseña: String): Usuario {
        if (!autenticacionRepo.hayConexion()) {
            throw NoConnectionException()
        }

        val emailLimpio = email.trim()
        if (!EMAIL_REGEX.matches(emailLimpio)) {
            throw InvalidEmailException()
        }

        if (contraseña.length < MIN_LONGITUD_CONTRASENA) {
            throw WeakPasswordException()
        }

        return autenticacionRepo.registrar(emailLimpio, contraseña)
    }

    suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        val correoNormalizado = email.trim()
        if (!EMAIL_REGEX.matches(correoNormalizado)) {
            throw InvalidEmailException()
        }

        if (contraseña.isEmpty()) {
            throw WrongPasswordException()
        }

        return autenticacionRepo.iniciarSesion(correoNormalizado, contraseña)
    }

    suspend fun cerrarSesion(): Boolean {
        // 1. HU03-E04: comprobar que existe sesión activa real
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // 2. HU03-E03: comprobar conexión real con la base de datos
        if (!autenticacionRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // 3. HU03-E02: comprobar que la credencial sigue activa
        if (!autenticacionRepo.hayCredencialActiva()) {
            throw InactiveCredentialException()
        }

        // 4. HU03-E01: cerrar sesión en el repositorio
        return autenticacionRepo.cerrarSesion()
    }

    suspend fun obtenerUsuarioActual(): Usuario? = autenticacionRepo.obtenerUsuarioActual()
}