package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.tasks.await

/**
 * Implementación real de [AutenticacionRepo] contra Firebase Authentication.
 */
class FirebaseAutRepo(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AutenticacionRepo {

    override suspend fun cerrarSesion() {
        auth.signOut()
    }

    override suspend fun hayConexion(): Boolean {
        val ctx = context ?: return true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val red = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override suspend fun haySesionActiva(): Boolean = auth.currentUser != null

    override suspend fun hayCredencialActiva(): Boolean {
        val usuario = auth.currentUser ?: return false
        return try {
            val resultado = usuario.getIdToken(false).await()
            resultado.token != null
        } catch (e: FirebaseNetworkException) {
            throw NoConnectionException(cause = e)
        } catch (_: FirebaseAuthException) {
            false
        }
    }

    override fun obtenerUsuarioActual(): Usuario? {
        val email = auth.currentUser?.email ?: return null
        return Usuario(email = email)
    }
}