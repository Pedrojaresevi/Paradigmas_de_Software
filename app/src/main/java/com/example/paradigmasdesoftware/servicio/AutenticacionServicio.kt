package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo

/**
 * SUT (System Under Test) de la iteración 1: HU01 (registro), HU02 (inicio de sesión)
 * y HU03 (cierre de sesión).
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 */
class AutenticacionServicio(
    private val autenticacionRepo: AutenticacionRepo
) {
    companion object {
        private const val MIN_LONGITUD_CONTRASENA = 6
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    suspend fun registrar(email: String, contraseña: String): Usuario {
        // 1. HU01-E04: comprobar conexión real antes de operar
        if (!autenticacionRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // 2. HU01-E03 (caso a): comprobar formato válido del correo
        val emailLimpio = email.trim()
        if (!EMAIL_REGEX.matches(emailLimpio)) {
            throw InvalidEmailException()
        }

        // 3. HU01-E02: comprobar contraseña válida (no débil)
        if (contraseña.length < MIN_LONGITUD_CONTRASENA) {
            throw WeakPasswordException()
        }

        // 4. HU01-E01 y HU01-E03 (caso b): persistir (el repo lanza UserAlreadyExistsException si ya existe)
        return autenticacionRepo.registrar(emailLimpio, contraseña)
    }

    suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        // HU02-E03: formato de email inválido
        val correoNormalizado = email.trim()
        if (!EMAIL_REGEX.matches(correoNormalizado)) {
            throw InvalidEmailException()
        }

        // HU02-E02: contraseña vacía
        if (contraseña.isEmpty()) {
            throw WrongPasswordException()
        }

        // HU02-E04 (UserNotFoundException) y HU02-E02 (WrongPasswordException) los lanza el repo
        return autenticacionRepo.iniciarSesion(correoNormalizado, contraseña)
    }

    suspend fun cerrarSesion(): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio comprueba internamente el estado real de la sesión,
        //   de la conexión y de la credencial (nunca se reciben como parámetros)
        //   HU03-E04 → SessionNotActiveException
        //   HU03-E03 → NoConnectionException
        //   HU03-E02 → InactiveCredentialException
        throw NotImplementedError("SUT sin implementar todavía")
    }
}