package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Usuario

/**
 * Implementación real contra Firebase Authentication.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseAutRepo : AutenticacionRepo {

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        // TODO ATDD: implementar con Firebase Authentication en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        // TODO ATDD: implementar con Firebase Authentication en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun cerrarSesion(): Boolean {
        // TODO ATDD: implementar con Firebase Authentication en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayUsuarioRegistrado(email: String): Boolean {
        // TODO ATDD: implementar consultando FirebaseAuth en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun haySesionActiva(): Boolean {
        // TODO ATDD: implementar consultando FirebaseAuth.currentUser en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayCredencialActiva(): Boolean {
        // TODO ATDD: implementar consultando la credencial de Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun obtenerUsuarioActual(): Usuario? {
        // TODO ATDD: implementar consultando FirebaseAuth.currentUser en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun actualizarEmailSesion(nuevoEmail: String): Boolean {
        // TODO ATDD (HU05): implementar actualizando el email del usuario
        // autenticado en mini-iteraciones (sesión y sesión persistida)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun restaurarSesion(email: String?): Boolean {
        // TODO ATDD (HU32): implementar reactivando la sesión en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
