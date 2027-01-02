package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.util.Conectividad
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Implementación real contra Firebase Authentication (patrón Adapter).
 *
 * Traduce los errores de Firebase a las excepciones de dominio del proyecto
 * para que los servicios no dependan del proveedor. La sesión es REAL: vive
 * en FirebaseAuth.currentUser, nunca en un booleano del cliente.
 *
 * Nota: Firebase protege la enumeración de correos, por lo que
 * [hayUsuarioRegistrado] se resuelve con la identidad de la sesión activa.
 *
 * ATDD: actualizarEmailSesion (HU05) sigue sin implementar para que sus
 * pruebas de aceptación fallen; el resto de métodos es cableado real de la
 * app (ningún AT usa esta clase: los AT trabajan con dobles en memoria).
 */
class FirebaseAutRepo(private val context: Context) : AutenticacionRepo {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    override suspend fun registrar(email: String, contraseña: String): Usuario =
        withContext(Dispatchers.IO) {
            try {
                val resultado = auth.createUserWithEmailAndPassword(email, contraseña).await()
                val firebaseUser = resultado.user ?: throw UserNotFoundException()
                Usuario(id = firebaseUser.uid, email = firebaseUser.email ?: email)
            } catch (ex: FirebaseAuthUserCollisionException) {
                throw UserAlreadyExistsException()
            } catch (ex: FirebaseAuthWeakPasswordException) {
                throw WeakPasswordException()
            } catch (ex: FirebaseNetworkException) {
                throw NoConnectionException()
            } catch (ex: FirebaseAuthInvalidCredentialsException) {
                throw InvalidEmailException()
            }
        }

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario =
        withContext(Dispatchers.IO) {
            try {
                val resultado = auth.signInWithEmailAndPassword(email, contraseña).await()
                val firebaseUser = resultado.user ?: throw UserNotFoundException()
                Usuario(id = firebaseUser.uid, email = firebaseUser.email ?: email)
            } catch (ex: FirebaseAuthInvalidUserException) {
                throw UserNotFoundException()
            } catch (ex: FirebaseNetworkException) {
                throw NoConnectionException()
            } catch (ex: FirebaseAuthInvalidCredentialsException) {
                // Firebase no distingue email inexistente de contraseña errónea
                // (protección contra enumeración): solo el formato es comprobable.
                if (ex.errorCode == CODIGO_EMAIL_MAL_FORMATO) throw InvalidEmailException()
                throw WrongPasswordException()
            }
        }

    override suspend fun cerrarSesion(): Boolean = withContext(Dispatchers.IO) {
        auth.signOut()
        true
    }

    override suspend fun hayUsuarioRegistrado(email: String): Boolean =
        withContext(Dispatchers.IO) {
            // Sin enumeración de correos: el registro solo es consultable a
            // través de la identidad de la sesión activa.
            auth.currentUser?.email.equals(email, ignoreCase = true)
        }

    override suspend fun haySesionActiva(): Boolean = withContext(Dispatchers.IO) {
        auth.currentUser != null
    }

    override suspend fun hayCredencialActiva(): Boolean = withContext(Dispatchers.IO) {
        // La credencial existe mientras haya un usuario autenticado.
        auth.currentUser != null
    }

    override suspend fun hayConexion(): Boolean = Conectividad.hayConexion(context)

    override suspend fun obtenerUsuarioActual(): Usuario? = withContext(Dispatchers.IO) {
        auth.currentUser?.let { Usuario(id = it.uid, email = it.email ?: "") }
    }

    override suspend fun actualizarEmailSesion(nuevoEmail: String): Boolean {
        // TODO ATDD (HU05): implementar actualizando el email del usuario
        // autenticado en mini-iteraciones (sesión y sesión persistida)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    private companion object {
        const val CODIGO_EMAIL_MAL_FORMATO = "ERROR_INVALID_EMAIL"
    }
}
