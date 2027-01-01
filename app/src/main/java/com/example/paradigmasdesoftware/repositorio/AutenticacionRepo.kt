package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Contrato que define las operaciones de autenticación necesarias para HU03.
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación (patrón Repository).
 */
interface AutenticacionRepo {
    suspend fun cerrarSesion()

    /** Consulta si el dispositivo tiene conexión a la BBDD. */
    suspend fun hayConexion(): Boolean

    /** Consulta si existe una sesión iniciada actualmente. */
    suspend fun haySesionActiva(): Boolean

    /** Consulta si las credenciales de la sesión actual siguen activas (no expiradas). */
    suspend fun hayCredencialActiva(): Boolean

    /** Devuelve el usuario autenticado actual, o null si no hay sesión. */
    fun obtenerUsuarioActual(): Usuario?
}