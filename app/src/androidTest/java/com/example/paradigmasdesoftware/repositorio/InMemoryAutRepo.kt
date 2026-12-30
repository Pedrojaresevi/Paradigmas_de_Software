package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [AutenticacionRepo] para ejecutar las pruebas de
 * aceptación de la HU02 de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (usuarios, contraseñas, sesión) para que el GIVEN prepare
 * las cuentas registradas y el THEN verifique que un error no abre la sesión.
 */
class InMemoryAutRepo : AutenticacionRepo {

    /** Usuarios registrados: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Credenciales: email -> contraseña. */
    val contraseñas = mutableMapOf<String, String>()

    /** Usuario con la sesión abierta; null si no hay nadie logueado. */
    var usuarioEnSesion: Usuario? = null

    /** Estado real de la sesión. */
    val sesionActiva: Boolean
        get() = usuarioEnSesion != null

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        if (!usuarios.containsKey(email)) throw UserNotFoundException()
        if (contraseñas[email] != contraseña) throw WrongPasswordException()
        val usuario = usuarios.getValue(email)
        usuarioEnSesion = usuario
        return usuario
    }
}