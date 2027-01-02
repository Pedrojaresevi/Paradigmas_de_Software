package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Contrato que define qué operaciones de autenticación ofrece el repositorio.
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación (patrón Repository).
 *
 * Solo contiene operaciones de persistencia y consultas de estado: la sesión y
 * la credencial se consultan aquí porque este repositorio es el que las gestiona.
 */
interface AutenticacionRepo {
    suspend fun registrar(email: String, contraseña: String): Usuario
    suspend fun iniciarSesion(email: String, contraseña: String): Usuario
    suspend fun cerrarSesion(): Boolean

    // Consultas de estado: el servicio comprueba el estado real del repositorio
    // en lugar de recibirlo como parámetro booleano del cliente.
    suspend fun hayUsuarioRegistrado(email: String): Boolean
    suspend fun haySesionActiva(): Boolean
    suspend fun hayCredencialActiva(): Boolean
    suspend fun hayConexion(): Boolean

    /**
     * Consulta: devuelve el usuario de la sesión activa o null si no hay nadie
     * logueado. La UI lo usa para saber con qué email se guarda cada dato
     * (por ejemplo el lugar de interés de la HU11).
     */
    suspend fun obtenerUsuarioActual(): Usuario?
}
