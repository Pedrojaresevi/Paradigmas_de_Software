package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * Implementación real de [CuentaRepo] contra Firebase Authentication.
 */

class FirebaseCuentaRepo(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : CuentaRepo {

    override suspend fun eliminarCuenta(email: String): Boolean {
        val usuario = auth.currentUser ?: return false
        if (!usuario.email.equals(email, ignoreCase = true)) return false
        usuario.delete().await()
        return true
    }

    override suspend fun modificarDatos(emailActual: String, nuevoEmail: String): Boolean {
        // TODO ATDD: implementar con Firebase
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
}
