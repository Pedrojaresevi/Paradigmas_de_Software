package com.example.paradigmasdesoftware.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InactiveCredentialException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de Cuenta y ajustes / Cierre de sesión (HU03).
 * Delega el cierre de sesión en [AutenticacionServicio] y traduce las
 * excepciones reales del dominio a [PerfilUiState].
 */
class PerfilViewModel(
    private val autenticacionServicio: AutenticacionServicio
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        cargarUsuarioActual()
    }

    private fun cargarUsuarioActual() {
        viewModelScope.launch {
            val usuario = autenticacionServicio.obtenerUsuarioActual() ?: return@launch
            val nombreDerivado = usuario.email
                .substringBefore("@")
                .replace('.', ' ')
                .replace('_', ' ')
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .joinToString(" ") { palabra ->
                    palabra.replaceFirstChar { it.uppercase() }
                }
            _uiState.update {
                it.copy(
                    nombreUsuario = nombreDerivado.ifBlank { "Usuario" },
                    email = usuario.email
                )
            }
        }
    }

    fun onSolicitarCerrarSesion() {
        _uiState.update { it.copy(mostrarConfirmacionCierre = true, mensajeError = null) }
    }

    fun onCancelarCierreSesion() {
        _uiState.update { it.copy(mostrarConfirmacionCierre = false) }
    }

    fun confirmarCerrarSesion() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    cargando = true,
                    mensajeError = null
                )
            }
            try {
                autenticacionServicio.cerrarSesion()
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmacionCierre = false,
                        sesionCerrada = true
                    )
                }
            } catch (e: SessionNotActiveException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmacionCierre = false,
                        mensajeError = e.message ?: "No hay ninguna sesión activa"
                    )
                }
            } catch (e: NoConnectionException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmacionCierre = false,
                        mensajeError = e.message ?: "No hay conexión con la base de datos"
                    )
                }
            } catch (e: InactiveCredentialException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmacionCierre = false,
                        sesionExpirada = true,
                        mensajeError = e.message ?: "La credencial de sesión no está activa"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mostrarConfirmacionCierre = false,
                        mensajeError = e.message ?: "Error inesperado al cerrar sesión"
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
            return PerfilViewModel(autenticacionServicio) as T
        }
    }
}