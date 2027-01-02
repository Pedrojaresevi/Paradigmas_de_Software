package com.example.paradigmasdesoftware.ui.autenticacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun cambiarCorreo(valor: String) {
        _estado.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }
    }

    fun cambiarClave(valor: String) {
        _estado.update { it.copy(clave = valor, errorClave = null, errorGeneral = null) }
    }

    fun alternarClaveVisible() {
        _estado.update { it.copy(claveVisible = !it.claveVisible) }
    }

    fun reiniciar() {
        _estado.value = LoginUiState()
    }

    fun acceder() {
        val actual = _estado.value
        viewModelScope.launch {
            _estado.update {
                it.copy(
                    procesando = true,
                    errorCorreo = null,
                    errorClave = null,
                    errorGeneral = null
                )
            }
            try {
                val usuario = autenticacionServicio.iniciarSesion(
                    email = actual.correo,
                    contraseña = actual.clave
                )
                _estado.update {
                    it.copy(
                        procesando = false,
                        correoAutenticado = usuario.email
                    )
                }
            } catch (_: InvalidEmailException) {
                _estado.update {
                    it.copy(
                        procesando = false,
                        errorCorreo = "El formato del correo electrónico no es válido."
                    )
                }
            } catch (_: UserNotFoundException) {
                _estado.update {
                    it.copy(
                        procesando = false,
                        errorCorreo = "No encontramos ninguna cuenta con ese correo."
                    )
                }
            } catch (_: WrongPasswordException) {
                _estado.update {
                    it.copy(
                        procesando = false,
                        errorClave = "La contraseña introducida no es correcta."
                    )
                }
            } catch (_: NoConnectionException) {
                _estado.update {
                    it.copy(
                        procesando = false,
                        errorGeneral = "Sin conexión. Verifica tu red antes de volver a intentarlo."
                    )
                }
            } catch (e: Exception) {
                _estado.update {
                    it.copy(
                        procesando = false,
                        errorGeneral = e.localizedMessage ?: "No ha sido posible iniciar sesión."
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
            return LoginViewModel(autenticacionServicio) as T
        }
    }
}