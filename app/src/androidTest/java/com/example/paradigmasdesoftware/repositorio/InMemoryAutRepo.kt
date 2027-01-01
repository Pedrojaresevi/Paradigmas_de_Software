package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Doble en memoria de [AutenticacionRepo] para ejecutar las pruebas de
 * aceptación de la HU03 de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (sesión, conexión y credencial) para que el GIVEN prepare
 * cada escenario y el THEN verifique que un error no altera el estado.
 */
class InMemoryAutRepo : AutenticacionRepo {

    /** Usuario con la sesión abierta; null si no hay sesión activa. */
    var usuarioEnSesion: Usuario? = null

    /** Estado real de la conexión con la BBDD. */
    var conexionDisponible: Boolean = true

    /** Indica si la credencial/token de la sesión sigue vigente. */
    var credencialActiva: Boolean = true

    /** Estado derivado de si existe sesión abierta. */
    val sesionActiva: Boolean
        get() = usuarioEnSesion != null

    override suspend fun cerrarSesion() {
        usuarioEnSesion = null
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun haySesionActiva(): Boolean = sesionActiva

    override suspend fun hayCredencialActiva(): Boolean = credencialActiva

    override fun obtenerUsuarioActual(): Usuario? = usuarioEnSesion
}