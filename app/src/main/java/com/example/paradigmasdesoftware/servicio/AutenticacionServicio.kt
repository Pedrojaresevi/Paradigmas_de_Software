package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la HU02: inicio de sesión.
 * Valida las reglas de negocio (formato de correo electrónico) y delega
 * la verificación de credenciales en [AutenticacionRepo].
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        val emailLimpio = email.trim()

        // HU02-E03: validar formato de email antes de consultar la BBDD
        if (!EMAIL_REGEX.matches(emailLimpio)) {
            throw InvalidEmailException()
        }

        // HU02-E04 (UserNotFoundException), HU02-E02 (WrongPasswordException) y HU02-E01 (válido)
        return autenticacionRepo.iniciarSesion(emailLimpio, contraseña)
    }
}