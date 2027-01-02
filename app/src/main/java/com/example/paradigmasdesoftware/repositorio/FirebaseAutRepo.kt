package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.paradigmasdesoftware.modelo.Usuario
import com.google.firebase.auth.FirebaseAuth

/**
 * Implementación real contra Firebase Authentication.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseAutRepo(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    ) : AutenticacionRepo {

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        // TODO ATDD: implementar con Firebase Authentication en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        // TODO ATDD: implementar con Firebase Authentication en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun cerrarSesion(): Boolean {
        auth.signOut()
        return true
    }


    override suspend fun haySesionActiva(): Boolean = auth.currentUser != null


    override suspend fun hayCredencialActiva(): Boolean {
        // TODO ATDD: implementar consultando la credencial de Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        val ctx = context ?: return true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val red = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override suspend fun obtenerUsuarioActual(): Usuario? {
        val usuario = auth.currentUser ?: return null
        val email = usuario.email ?: return null
        return Usuario(id = usuario.uid, email = email)
    }

    override suspend fun actualizarEmailSesion(nuevoEmail: String): Boolean {
        // TODO ATDD (HU05): implementar actualizando el email del usuario
        // autenticado en mini-iteraciones (sesión y sesión persistida)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
