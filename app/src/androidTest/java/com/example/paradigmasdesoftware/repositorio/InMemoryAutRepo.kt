package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Email del usuario de prueba que queda logueado cuando un AT solo escribe
 * `sesionActiva = true`.
 */
const val EMAIL_SESION_PRUEBA = "ana@uji.es"

/**
 * Doble en memoria de [AutenticacionRepo] para ejecutar las pruebas de
 * aceptación de HU04 de forma aislada de Firebase (patrón Repository).
 */
class InMemoryAutRepo : AutenticacionRepo {

    /** Usuarios registrados: email -> usuario. */
    val usuarios = mutableMapOf<String, Usuario>()

    /** Usuario con la sesión abierta; null si no hay nadie logueado. */
    var usuarioEnSesion: Usuario? = null

    /**
     * Estado real de la sesión (lo consulta el servicio vía haySesionActiva).
     * Vive encima de [usuarioEnSesion]: no hay sesión sin un usuario detrás.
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

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun cerrarSesion(): Boolean {
        usuarioEnSesion = null
        return true
    }

    override suspend fun haySesionActiva(): Boolean = sesionActiva

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun obtenerUsuarioActual(): Usuario? =
        if (sesionActiva) usuarioEnSesion else null
}