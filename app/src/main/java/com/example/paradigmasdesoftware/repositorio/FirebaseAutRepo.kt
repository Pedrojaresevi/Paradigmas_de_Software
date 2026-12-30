package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await

/**
 * Implementación real de [AutenticacionRepo] contra Firebase Authentication.
 */
class FirebaseAutRepo(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AutenticacionRepo {

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        try {
            val resultado = auth.createUserWithEmailAndPassword(email, contraseña).await()
            val emailRegistrado = resultado.user?.email ?: email
            return Usuario(email = emailRegistrado)
        } catch (e: FirebaseAuthUserCollisionException) {
            throw UserAlreadyExistsException(cause = e)
        } catch (e: FirebaseAuthWeakPasswordException) {
            throw WeakPasswordException(cause = e)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw InvalidEmailException(cause = e)
        } catch (e: FirebaseNetworkException) {
            throw NoConnectionException(cause = e)
        }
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