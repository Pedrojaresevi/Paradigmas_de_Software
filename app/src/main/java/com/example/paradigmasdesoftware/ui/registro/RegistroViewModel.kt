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
 * ViewModel del flujo de registro de HU01 (5 pantallas de Figma Nexo).
 * Delega las reglas de negocio en [AutenticacionServicio] usando las
 * excepciones reales del dominio.
 */
class RegistroViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    companion object {
        // Código OTP de demostración (Firebase Auth envía enlace, no código de 6 dígitos)
        const val CODIGO_VERIFICACION_DEMO = "123456"
    }

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun irACrearCuenta() {
        _uiState.update { it.copy(paso = PasoRegistro.CREAR_CUENTA, mensajeError = null) }
    }

    fun volverAtras() {
        _uiState.update { estado ->
            val anterior = when (estado.paso) {
                PasoRegistro.CREAR_CUENTA -> PasoRegistro.BIENVENIDA
                PasoRegistro.VERIFICAR_CORREO,
                PasoRegistro.CODIGO_INVALIDO -> PasoRegistro.CREAR_CUENTA
                else -> estado.paso
            }
            estado.copy(paso = anterior, mensajeError = null)
        }
    }

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update { it.copy(nombreCompleto = nuevoNombre, mensajeError = null) }
    }

    fun onEmailChange(nuevoEmail: String) {
        _uiState.update { it.copy(email = nuevoEmail, mensajeError = null) }
    }

    fun onContraseñaChange(nuevaContraseña: String) {
        _uiState.update { it.copy(contraseña = nuevaContraseña, mensajeError = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onAceptaTerminosChange(acepta: Boolean) {
        _uiState.update { it.copy(aceptaTerminos = acepta, mensajeError = null) }
    }

    fun registrar() {
        val estado = _uiState.value
        if (!estado.aceptaTerminos) {
            _uiState.update {
                it.copy(mensajeError = "Debes aceptar los Términos de uso y la Política de privacidad.")
            }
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
                    it.copy(
                        cargando = false,
                        usuarioRegistrado = usuario,
                        codigoVerificacion = "",
                        segundosReenvio = 42,
                        paso = PasoRegistro.VERIFICAR_CORREO
                    )
                }
            } catch (e: NoConnectionException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "No hay conexión con la base de datos")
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
                    it.copy(cargando = false, mensajeError = e.message ?: "Ya existe un usuario con ese correo")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = e.message ?: "Error inesperado al registrar la cuenta")
                }
            }
        }
    }

    fun onCodigoChange(nuevoCodigo: String) {
        val limpio = nuevoCodigo.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(
                codigoVerificacion = limpio,
                mensajeError = null
            )
        }
    }

    fun borrarCodigo() {
        _uiState.update { it.copy(codigoVerificacion = "", mensajeError = null) }
    }

    fun verificarCodigo() {
        val codigo = _uiState.value.codigoVerificacion
        if (codigo.length == 6 && codigo == CODIGO_VERIFICACION_DEMO) {
            _uiState.update {
                it.copy(paso = PasoRegistro.COMPLETADO, mensajeError = null)
            }
        } else {
            _uiState.update {
                it.copy(paso = PasoRegistro.CODIGO_INVALIDO)
            }
        }
    }

    fun reintentarVerificacion() {
        _uiState.update {
            it.copy(
                paso = PasoRegistro.VERIFICAR_CORREO,
                codigoVerificacion = "",
                mensajeError = null
            )
        }
    }

    fun reenviarCodigo() {
        _uiState.update {
            it.copy(
                paso = PasoRegistro.VERIFICAR_CORREO,
                codigoVerificacion = "",
                segundosReenvio = 42,
                mensajeError = null
            )
        }
    }

    fun tickReenvio() {
        _uiState.update { estado ->
            if (estado.segundosReenvio > 0) estado.copy(segundosReenvio = estado.segundosReenvio - 1)
            else estado
        }
    }

    fun cambiarCorreo() {
        _uiState.update {
            it.copy(
                paso = PasoRegistro.CREAR_CUENTA,
                codigoVerificacion = "",
                mensajeError = null
            )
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