package com.example.paradigmasdesoftware.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de inicio de sesión (HU02).
 * No contiene reglas de negocio: delega en [AutenticacionServicio] y traduce
 * resultados y excepciones a [LoginUiState].
 */
class LoginViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update { it.copy(email = nuevoEmail, mensajeError = null) }
    }

    fun onContraseñaChange(nuevaContraseña: String) {
        _uiState.update { it.copy(contraseña = nuevaContraseña, mensajeError = null) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value

        if (estado.contraseña.isBlank()) {
            _uiState.update { it.copy(mensajeError = "Introduce tu contraseña") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            try {
                val usuario = autenticacionServicio.iniciarSesion(
                    email = estado.email,
                    contraseña = estado.contraseña
                )
                _uiState.update {
                    it.copy(cargando = false, usuarioAutenticado = usuario)
                }
            } catch (e: InvalidEmailException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "El formato del correo electrónico no es válido")
                }
            } catch (e: UserNotFoundException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "No existe ningún usuario registrado con ese email")
                }
            } catch (e: WrongPasswordException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "La contraseña es incorrecta")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "Error inesperado al iniciar sesión")
                }
            }
        }
    }

    class Factory(
        private val autenticacionServicio: AutenticacionServicio
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(autenticacionServicio) as T
        }
    }
}