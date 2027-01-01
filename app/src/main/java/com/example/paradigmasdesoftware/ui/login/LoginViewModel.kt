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
 * ViewModel del flujo de inicio de sesión de HU02 (5 pantallas de Figma Nexo).
 * Delega las validaciones en [AutenticacionServicio] usando las excepciones
 * reales del dominio (InvalidEmailException, UserNotFoundException, WrongPasswordException).
 */
class LoginViewModel(
    private val autenticacionServicio: AutenticacionServicio,
    private val onEnviarRecuperacion: suspend (String) -> Unit = {}
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update { it.copy(email = nuevoEmail, errorEmail = null, mensajeError = null) }
    }

    fun onContraseñaChange(nuevaContraseña: String) {
        _uiState.update { it.copy(contraseña = nuevaContraseña, errorPassword = null, mensajeError = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onRecordarSesionChange(recordar: Boolean) {
        _uiState.update { it.copy(recordarSesion = recordar) }
    }

    fun iniciarSesion() {
        val estado = _uiState.value
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    errorEmail = null,
                    errorPassword = null,
                    mensajeError = null
                )
            }
            try {
                val usuario = autenticacionServicio.iniciarSesion(
                    email = estado.email,
                    contraseña = estado.contraseña
                )
                _uiState.update {
                    it.copy(
                        cargando = false,
                        usuarioAutenticado = usuario,
                        paso = PasoLogin.INICIO_NEXO
                    )
                }
            } catch (e: InvalidEmailException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoLogin.CREDENCIALES_INCORRECTAS,
                        mensajeError = e.message ?: "Correo o contraseña incorrectos",
                        errorEmail = "Comprueba que este correo sea el de tu cuenta.",
                        errorPassword = "La contraseña no coincide con este correo."
                    )
                }
            } catch (e: UserNotFoundException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoLogin.CREDENCIALES_INCORRECTAS,
                        mensajeError = e.message ?: "No existe ningún usuario con ese correo",
                        errorEmail = "Comprueba que este correo sea el de tu cuenta.",
                        errorPassword = "La contraseña no coincide con este correo."
                    )
                }
            } catch (e: WrongPasswordException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoLogin.CREDENCIALES_INCORRECTAS,
                        mensajeError = "Correo o contraseña incorrectos",
                        errorEmail = "Comprueba que este correo sea el de tu cuenta.",
                        errorPassword = "La contraseña no coincide con este correo."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoLogin.CREDENCIALES_INCORRECTAS,
                        mensajeError = e.message ?: "Error inesperado al iniciar sesión",
                        errorEmail = "Comprueba que este correo sea el de tu cuenta.",
                        errorPassword = "La contraseña no coincide con este correo."
                    )
                }
            }
        }
    }

    fun irARecuperarContrasena() {
        _uiState.update {
            it.copy(
                paso = PasoLogin.RECUPERAR_CONTRASENA,
                emailRecuperacion = it.email,
                errorRecuperacion = null
            )
        }
    }

    fun onEmailRecuperacionChange(nuevoEmail: String) {
        _uiState.update { it.copy(emailRecuperacion = nuevoEmail, errorRecuperacion = null) }
    }

    fun enviarInstrucciones() {
        val correo = _uiState.value.emailRecuperacion.trim()
        if (!correo.contains("@") || !correo.contains(".")) {
            _uiState.update { it.copy(errorRecuperacion = "Introduce un correo electrónico válido.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorRecuperacion = null) }
            try {
                onEnviarRecuperacion(correo)
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoLogin.INSTRUCCIONES_ENVIADAS
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorRecuperacion = e.message ?: "No se pudo enviar el correo de recuperación."
                    )
                }
            }
        }
    }

    fun volverAIniciarSesion() {
        _uiState.update {
            it.copy(
                paso = PasoLogin.INICIAR_SESION,
                errorEmail = null,
                errorPassword = null,
                mensajeError = null,
                errorRecuperacion = null
            )
        }
    }

    class Factory(
        private val autenticacionServicio: AutenticacionServicio,
        private val onEnviarRecuperacion: suspend (String) -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(autenticacionServicio, onEnviarRecuperacion) as T
        }
    }
}