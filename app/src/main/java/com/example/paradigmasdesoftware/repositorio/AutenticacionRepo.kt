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
     * Consulta: devuelve el usuario que tiene la sesión abierta o null si no
     * hay nadie logueado. Es la identidad con la que cada servicio decide qué
     * datos son SUYOS: nadie puede leer los datos de otra persona.
     */
    suspend fun obtenerUsuarioActual(): Usuario?

    /**
     * Mueve la identidad de la sesión (y la persistida) al nuevo correo
     * cuando el usuario cambia el suyo (HU05-E01). Si la sesión siguiera
     * apuntando al correo viejo, en cuanto confirmara el cambio perdería el
     * acceso a todos sus datos, que a partir de ese momento llevan el correo
     * nuevo.
     *
     * @param nuevoEmail correo recién confirmado para la cuenta.
     * @return false si no había ninguna sesión abierta.
     */
    suspend fun actualizarEmailSesion(nuevoEmail: String): Boolean

    /**
     * Reactiva la sesión persistida tras un reinicio inesperado (HU32).
     *
     * @param email identidad que había quedado guardada en el estado de la
     *             aplicación; null si solo hay la credencial persistida.
     */
    suspend fun restaurarSesion(email: String? = null): Boolean
}
