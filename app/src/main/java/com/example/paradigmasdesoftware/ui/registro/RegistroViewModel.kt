package com.example.paradigmasdesoftware.ui.autenticacion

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
 * ViewModel del flujo de registro de cuenta (HU01).
 * Delega las validaciones y persistencia en [AutenticacionServicio] y traduce
 * las excepciones del dominio a mensajes visibles en [RegistroUiState].
 */
class RegistroViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update {
            it.copy(
                email = nuevoEmail,
                errorEmail = null,
                mensajeErrorGeneral = null
            )
        }
    }

    fun onContrasenaChange(nuevaContrasena: String) {
        _uiState.update {
            it.copy(
                contrasena = nuevaContrasena,
                errorContrasena = null,
                errorConfirmarContrasena = null,
                mensajeErrorGeneral = null
            )
        }
    }

    fun onConfirmarContrasenaChange(nuevaConfirmacion: String) {
        _uiState.update {
            it.copy(
                confirmarContrasena = nuevaConfirmacion,
                errorConfirmarContrasena = null,
                mensajeErrorGeneral = null
            )
        }
    }

    fun toggleMostrarContrasena() {
        _uiState.update { it.copy(mostrarContrasena = !it.mostrarContrasena) }
    }

    fun toggleMostrarConfirmarContrasena() {
        _uiState.update { it.copy(mostrarConfirmarContrasena = !it.mostrarConfirmarContrasena) }
    }

    fun reiniciarFormulario() {
        _uiState.value = RegistroUiState()
    }

    fun registrar() {
        val estado = _uiState.value

        if (estado.confirmarContrasena.isNotEmpty() && estado.contrasena != estado.confirmarContrasena) {
            _uiState.update {
                it.copy(errorConfirmarContrasena = "Las contraseñas no coinciden.")
            }
            return
        }

        if (estado.confirmarContrasena.isEmpty() && estado.contrasena.isNotEmpty()) {
            _uiState.update {
                it.copy(errorConfirmarContrasena = "Confirma tu contraseña para continuar.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    errorEmail = null,
                    errorContrasena = null,
                    errorConfirmarContrasena = null,
                    mensajeErrorGeneral = null
                )
            }

            try {
                val usuario = autenticacionServicio.registrar(
                    email = estado.email,
                    contraseña = estado.contrasena
                )
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoRegistro.CUENTA_CREADA,
                        emailRegistrado = usuario.email
                    )
                }
            } catch (e: InvalidEmailException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorEmail = "Introduce un correo electrónico válido."
                    )
                }
            } catch (e: WeakPasswordException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorContrasena = "La contraseña debe tener al menos 6 caracteres."
                    )
                }
            } catch (e: UserAlreadyExistsException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        errorEmail = "Ya existe una cuenta registrada con este correo."
                    )
                }
            } catch (e: NoConnectionException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeErrorGeneral = "Sin conexión a internet. Revisa tu red e inténtalo de nuevo."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeErrorGeneral = e.message ?: "No se pudo completar el registro."
                    )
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