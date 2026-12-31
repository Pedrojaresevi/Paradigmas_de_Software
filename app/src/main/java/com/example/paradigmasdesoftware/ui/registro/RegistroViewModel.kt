package com.example.paradigmasdesoftware.ui.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de registro (HU01).
 * No contiene reglas de negocio: delega en [AutenticacionServicio] y traduce
 * resultados y excepciones a [RegistroUiState].
 */
class RegistroViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update { it.copy(email = nuevoEmail, mensajeError = null) }
    }

    fun onContraseñaChange(nuevaContraseña: String) {
        _uiState.update { it.copy(contraseña = nuevaContraseña, mensajeError = null) }
    }

    fun onConfirmarContraseñaChange(nuevaConfirmacion: String) {
        _uiState.update { it.copy(confirmarContraseña = nuevaConfirmacion, mensajeError = null) }
    }

    fun registrar() {
        val estado = _uiState.value

        // Validación puramente de formulario UI (campo extra del Figma)
        if (estado.contraseña != estado.confirmarContraseña) {
            _uiState.update { it.copy(mensajeError = "Las contraseñas no coinciden") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            try {
                val usuario = autenticacionServicio.registrar(
                    email = estado.email,
                    contraseña = estado.contraseña
                )
                _uiState.update {
                    it.copy(cargando = false, usuarioRegistrado = usuario)
                }
            } catch (e: NoConnectionException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "Sin conexión a la base de datos")
                }
            } catch (e: InvalidEmailException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "El formato del correo electrónico no es válido")
                }
            } catch (e: WeakPasswordException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "La contraseña debe tener al menos 8 caracteres")
                }
            } catch (e: UserAlreadyExistsException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "Ya existe una cuenta con ese correo")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "Error inesperado al registrar la cuenta")
                }
            }
        }
    }

    class Factory(
        private val autenticacionServicio: AutenticacionServicio
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RegistroViewModel(autenticacionServicio) as T
        }
    }
}