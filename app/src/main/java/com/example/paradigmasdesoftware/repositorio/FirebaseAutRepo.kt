package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.tasks.await

/**
 * Implementación real contra Firebase Authentication.
 */
class FirebaseAutRepo(
    private val context: Context? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AutenticacionRepo {

    override suspend fun registrar(email: String, contraseña: String): Usuario {
        try {
            val resultado = auth.createUserWithEmailAndPassword(email, contraseña).await()
            val usuarioFirebase = resultado.user
            return Usuario(
                id = usuarioFirebase?.uid ?: "",
                email = usuarioFirebase?.email ?: email
            )
        } catch (e: FirebaseAuthUserCollisionException) {
            throw UserAlreadyExistsException()
        } catch (e: FirebaseAuthWeakPasswordException) {
            throw WeakPasswordException()
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw InvalidEmailException()
        } catch (e: FirebaseNetworkException) {
            throw NoConnectionException()
        }
    }

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        return try {
            val resultado = auth.signInWithEmailAndPassword(email, contraseña).await()
            val firebaseUser = resultado.user ?: throw UserNotFoundException()
            Usuario(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: email
            )
        } catch (e: FirebaseAuthInvalidUserException) {
            throw UserNotFoundException()
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            when (e.errorCode) {
                "ERROR_INVALID_EMAIL" -> throw InvalidEmailException()
                "ERROR_USER_NOT_FOUND" -> throw UserNotFoundException()
                else -> throw WrongPasswordException()
            }
        } catch (e: FirebaseNetworkException) {
            throw NoConnectionException()
        }
    }

    override suspend fun cerrarSesion(): Boolean {
        auth.signOut()
        return true
    }

    override suspend fun haySesionActiva(): Boolean = auth.currentUser != null

    override suspend fun hayCredencialActiva(): Boolean {
        val usuario = auth.currentUser ?: return false
        return try {
            val resultadoToken = usuario.getIdToken(true).await()
            !resultadoToken.token.isNullOrBlank()
        } catch (_: FirebaseAuthInvalidUserException) {
            false
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            false
        } catch (_: FirebaseNetworkException) {
            throw NoConnectionException()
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