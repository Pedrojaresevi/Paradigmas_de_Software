package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [AutenticacionRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (usuarios, sesión, credencial, conexión) para que el bloque
 * GIVEN de cada test pueda preparar el escenario real y el bloque THEN pueda
 * verificar que un error no altera el estado.
 *
 * Simula los fallos propios de la persistencia (usuario duplicado, credencial
 * incorrecta); las validaciones de negocio (formato de email, contraseña débil)
 * las realiza el servicio, que es el SUT.
 */
class InMemoryAutRepo : AutenticacionRepo {

    /** Usuarios registrados: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Credenciales: email -> contraseña. */
    val contraseñas = mutableMapOf<String, String>()

    /** Estado real de la sesión (lo consulta el servicio vía haySesionActiva). */
    var sesionActiva = false

    /** Estado real de la credencial (lo consulta el servicio vía hayCredencialActiva). */
    var credencialActiva = true

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Usuario de la sesión activa (lo consulta la UI vía obtenerUsuarioActual). */
    var usuarioActual: Usuario? = null

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        if (usuarios.containsKey(email)) throw UserAlreadyExistsException()
        val usuario = Usuario(email = email)
        usuarios[email] = usuario
        contraseñas[email] = contraseña
        return usuario
    }

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        if (!usuarios.containsKey(email)) throw UserNotFoundException()
        if (contraseñas[email] != contraseña) throw WrongPasswordException()
        sesionActiva = true
        usuarioActual = usuarios.getValue(email)
        return usuarios.getValue(email)
    }

    override suspend fun cerrarSesion(): Boolean {
        sesionActiva = false
        usuarioActual = null
        return true
    }

    override suspend fun hayUsuarioRegistrado(email: String): Boolean = usuarios.containsKey(email)

    override suspend fun haySesionActiva(): Boolean = sesionActiva

    override suspend fun hayCredencialActiva(): Boolean = credencialActiva

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun obtenerUsuarioActual(): Usuario? =
        if (sesionActiva) usuarioActual else null
}
