package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [AutenticacionRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (usuarios, contraseñas, conexión) para que el bloque GIVEN
 * de cada test prepare el escenario real y el bloque THEN verifique que un
 * error no altera el estado.
 *
 * Simula los fallos propios de la persistencia (usuario duplicado); las
 * validaciones de negocio (formato de email, contraseña débil) las realiza el
 * servicio, que es el SUT.
 */
class InMemoryAutRepo : AutenticacionRepo {

    /** Usuarios registrados: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Credenciales: email -> contraseña. */
    val contraseñas = mutableMapOf<String, String>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        if (usuarios.containsKey(email)) throw UserAlreadyExistsException()
        val usuario = Usuario(email = email)
        usuarios[email] = usuario
        contraseñas[email] = contraseña
        return usuario
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}