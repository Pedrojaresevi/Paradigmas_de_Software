package com.example.paradigmasdesoftware.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de inicio de sesión.
 *
 * Patrón MVVM: valida el formato local del formulario y traduce las
 * excepciones de dominio a estado de UI; delega la autenticación en
 * [AutenticacionRepo] (patrón Repository).
 *
 * Nota de integración: mientras la iteración 1 (HU01-HU03) sigue en fase
 * roja, se inyecta el repositorio real [com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo].
 * Cuando it-01 sincrice su verde, aquí se sustituirá por AutenticacionServicio
 * (Facade) sin tocar la vista.
 */
class LoginViewModel(
    private val autenticacionRepo: AutenticacionRepo
) : ViewModel() {

    companion object {
        const val MSG_EMAIL_OBLIGATORIO = "Introduce tu email."
        const val MSG_EMAIL_NO_VALIDO = "El formato del email no es válido."
        const val MSG_CONTRASENA_OBLIGATORIA = "Introduce tu contraseña."
        const val MSG_CONTRASENA_DEBIL = "La contraseña debe tener al menos 6 caracteres."
        const val MSG_CREDENCIALES = "El email o la contraseña no son correctos."
        const val MSG_CUENTA_EXISTE = "Ya existe una cuenta con ese email."
        const val MSG_SIN_CONEXION = "No hay conexión con el servicio. Inténtalo de nuevo."
        const val MSG_ERROR_GENERICO = "No se ha podido completar la operación. Inténtalo de nuevo."

        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update {
            it.copy(email = nuevoEmail, errorEmail = null, mensajeError = null)
        }
    }

    fun onContraseñaChange(nuevaContraseña: String) {
        _uiState.update {
            it.copy(contraseña = nuevaContraseña, errorContraseña = null, mensajeError = null)
        }
    }

    /** Inicia sesión con las credenciales introducidas (HU02 en la app real). */
    fun iniciarSesion() {
        val estado = _uiState.value
        val errores = validarFormulario(estado, exigirLongitudMinima = false)
        if (errores != null) {
            _uiState.update {
                it.copy(
                    errorEmail = errores.first,
                    errorContraseña = errores.second,
                    mensajeError = null
                )
            }
            return
        }
        autenticar { correo, contraseña ->
            autenticacionRepo.iniciarSesion(correo, contraseña)
        }
    }

    /** Crea la cuenta y queda iniciada la sesión (HU01 en la app real). */
    fun crearCuenta() {
        val estado = _uiState.value
        val errores = validarFormulario(estado, exigirLongitudMinima = true)
        if (errores != null) {
            _uiState.update {
                it.copy(
                    errorEmail = errores.first,
                    errorContraseña = errores.second,
                    mensajeError = null
                )
            }
            return
        }
        autenticar { correo, contraseña ->
            autenticacionRepo.registrar(correo, contraseña)
        }
    }

    private fun autenticar(operacion: suspend (String, String) -> Unit) {
        val estado = _uiState.value
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            try {
                operacion(estado.email.trim(), estado.contraseña)
                _uiState.update { it.copy(cargando = false, sesionIniciada = true) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = traducirError(error))
                }
            }
        }
    }

    /** @return par (errorEmail, errorContraseña) o null si el formulario es válido. */
    private fun validarFormulario(
        estado: LoginUiState,
        exigirLongitudMinima: Boolean
    ): Pair<String?, String?>? {
        val errorEmail = when {
            estado.email.isBlank() -> MSG_EMAIL_OBLIGATORIO
            !EMAIL_REGEX.matches(estado.email.trim()) -> MSG_EMAIL_NO_VALIDO
            else -> null
        }
        val errorContraseña = when {
            estado.contraseña.isBlank() -> MSG_CONTRASENA_OBLIGATORIA
            exigirLongitudMinima && estado.contraseña.length < 6 -> MSG_CONTRASENA_DEBIL
            else -> null
        }
        return if (errorEmail == null && errorContraseña == null) {
            null
        } else {
            errorEmail to errorContraseña
        }
    }

    private fun traducirError(error: Exception): String = when (error) {
        // En login, "no existe" y "contraseña errónea" se comunican juntos:
        // Firebase no distingue ambos casos (protección contra enumeración).
        is UserNotFoundException -> MSG_CREDENCIALES
        is WrongPasswordException -> MSG_CREDENCIALES
        is InvalidEmailException -> MSG_EMAIL_NO_VALIDO
        is UserAlreadyExistsException -> MSG_CUENTA_EXISTE
        is WeakPasswordException -> MSG_CONTRASENA_DEBIL
        is NoConnectionException -> MSG_SIN_CONEXION
        else -> MSG_ERROR_GENERICO
    }

    /** Fábrica: inyecta el repositorio de autenticación (Repository). */
    class Factory(
        private val autenticacionRepo: AutenticacionRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return LoginViewModel(autenticacionRepo) as T
        }
    }
}
