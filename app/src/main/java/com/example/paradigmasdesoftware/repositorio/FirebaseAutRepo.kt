package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.tasks.await

/**
 * Implementación real de [AutenticacionRepo] contra Firebase Authentication.
 */
class FirebaseAutRepo(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AutenticacionRepo {

    override suspend fun iniciarSesion(email: String, contraseña: String): Usuario {
        try {
            val resultado = auth.signInWithEmailAndPassword(email, contraseña).await()
            val emailAutenticado = resultado.user?.email ?: email
            return Usuario(email = emailAutenticado)
        } catch (e: FirebaseAuthInvalidUserException) {
            throw UserNotFoundException(cause = e)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw WrongPasswordException(cause = e)
        }
    }
}