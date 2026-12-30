package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Email del usuario de prueba que quedan logueados los AT cuando solo
 * escriben `sesionActiva = true`. Coincide con el propietario de los datos
 * que preparan los AT, de modo que la sesión y los datos siempre coinciden.
 */
const val EMAIL_SESION_PRUEBA = "ana@uji.es"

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

    /** Usuario con la sesión abierta; null si no hay nadie logueado. */
    var usuarioEnSesion: Usuario? = null

    /** Última sesión persistida, que se recupera tras un reinicio (HU32). */
    var sesionPersistida: Usuario? = null

    /**
     * Estado real de la sesión (lo consulta el servicio vía haySesionActiva).
     * Vive encima de [usuarioEnSesion]: no hay sesión sin un usuario detrás.
     * Al activarla sin usuario se usa el de prueba, para que los AT no tengan
     * que repetir la identidad en cada GIVEN.
     */
    var sesionActiva: Boolean
        get() = usuarioEnSesion != null
        set(value) {
            when {
                value && usuarioEnSesion == null ->
                    usuarioEnSesion = Usuario(email = EMAIL_SESION_PRUEBA)
                !value -> usuarioEnSesion = null
            }
        }

    /** Estado real de la credencial (lo consulta el servicio vía hayCredencialActiva). */
    var credencialActiva = true

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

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
        val usuario = usuarios.getValue(email)
        usuarioEnSesion = usuario
        sesionPersistida = usuario
        return usuario
    }

    override suspend fun cerrarSesion(): Boolean {
        usuarioEnSesion = null
        sesionPersistida = null
        return true
    }

    override suspend fun hayUsuarioRegistrado(email: String): Boolean = usuarios.containsKey(email)

    override suspend fun haySesionActiva(): Boolean = sesionActiva

    override suspend fun hayCredencialActiva(): Boolean = credencialActiva

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun obtenerUsuarioActual(): Usuario? =
        if (sesionActiva) usuarioEnSesion else null

    override suspend fun actualizarEmailSesion(nuevoEmail: String): Boolean {
        val habiaSesion = usuarioEnSesion != null
        val emailViejo = usuarioEnSesion?.email
        usuarioEnSesion = usuarioEnSesion?.copy(email = nuevoEmail)
        sesionPersistida = sesionPersistida?.copy(email = nuevoEmail)
        // Retiqueta la cuenta en el registro (usuarios y contraseñas): si no,
        // el usuario no podría iniciar sesión ni restaurar la sesión con el
        // correo nuevo. Tolerante a cuentas ausentes del registro: los AT que
        // solo fijan la sesión (sin registrar la cuenta) no deben romperse.
        if (emailViejo != null && emailViejo != nuevoEmail) {
            usuarios.remove(emailViejo)?.let {
                usuarios[nuevoEmail] = it.copy(email = nuevoEmail)
            }
            contraseñas.remove(emailViejo)?.let { contraseñas[nuevoEmail] = it }
        }
        return habiaSesion
    }

    override suspend fun restaurarSesion(email: String?): Boolean {
        val usuario = if (email != null) {
            usuarios[email] ?: return false
        } else {
            sesionPersistida ?: return false
        }
        sesionPersistida = usuario
        usuarioEnSesion = usuario
        return true
    }
}
