package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la HU01: registro de usuarios.
 * Contiene las reglas de negocio (conexión, formato de email y política de contraseña);
 * el repositorio únicamente persiste y comprueba unicidad.
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private const val LONGITUD_MINIMA_CONTRASENA = 8
    }

    suspend fun registrar(email: String, contraseña: String): Usuario {
        // HU01-E04: comprobar conexión real con la BBDD
        if (!autenticacionRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU01-E03 (caso a): validar formato de correo electrónico
        if (!EMAIL_REGEX.matches(email.trim())) {
            throw InvalidEmailException()
        }

        // HU01-E02: validar longitud mínima de contraseña (8 caracteres)
        if (contraseña.length < LONGITUD_MINIMA_CONTRASENA) {
            throw WeakPasswordException()
        }

        // HU01-E01 y HU01-E03 (caso b: UserAlreadyExistsException desde el repo)
        return autenticacionRepo.registrar(email.trim(), contraseña)
    }
}