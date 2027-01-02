package com.example.paradigmasdesoftware.ui.cuenta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.servicio.CuentaServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del flujo de eliminación de cuenta (HU04).
 * Delega la lógica en [CuentaServicio] y traduce las excepciones del dominio
 * a mensajes visibles en [EliminarCuentaUiState].
 */
class EliminarCuentaViewModel(
    private val cuentaServicio: CuentaServicio
) : ViewModel() {

    private val _uiState = MutableStateFlow(EliminarCuentaUiState())
    val uiState: StateFlow<EliminarCuentaUiState> = _uiState.asStateFlow()

    init {
        cargarUsuarioActual()
    }

    private fun cargarUsuarioActual() {
        viewModelScope.launch {
            val usuario = cuentaServicio.obtenerUsuarioActual() ?: return@launch
            val nombre = usuario.email
                .substringBefore("@")
                .replace('.', ' ')
                .replace('_', ' ')
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .joinToString(" ") { it.replaceFirstChar { ch -> ch.uppercase() } }
            _uiState.update {
                it.copy(
                    nombreUsuario = nombre.ifBlank { "Usuario" },
                    email = usuario.email
                )
            }
        }
    }

    fun irAAdvertencia() {
        _uiState.update {
            it.copy(
                paso = PasoEliminarCuenta.ADVERTENCIA,
                mensajeError = null
            )
        }
    }

    fun abrirConfirmacion() {
        _uiState.update {
            it.copy(
                paso = PasoEliminarCuenta.CONFIRMAR_ELIMINACION,
                textoConfirmacion = "",
                entiendePermanencia = false,
                mensajeError = null
            )
        }
    }

    fun cancelarConfirmacion() {
        _uiState.update {
            it.copy(
                paso = PasoEliminarCuenta.ADVERTENCIA,
                mensajeError = null
            )
        }
    }

    fun volverACuentaYAjustes() {
        _uiState.update {
            it.copy(
                paso = PasoEliminarCuenta.CUENTA_Y_AJUSTES,
                mensajeError = null
            )
        }
    }

    fun onTextoConfirmacionChange(nuevoTexto: String) {
        _uiState.update { it.copy(textoConfirmacion = nuevoTexto, mensajeError = null) }
    }

    fun onEntiendePermanenciaChange(acepta: Boolean) {
        _uiState.update { it.copy(entiendePermanencia = acepta, mensajeError = null) }
    }

    fun confirmarEliminacion() {
        val estado = _uiState.value
        val confirmacionValida = estado.confirmacionCompleta

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            try {
                val eliminada = cuentaServicio.eliminarCuenta(
                    email = estado.email,
                    confirmacion = confirmacionValida
                )
                if (eliminada) {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            paso = PasoEliminarCuenta.CUENTA_ELIMINADA
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo eliminar la cuenta."
                        )
                    }
                }
            } catch (e: OperationCancelledException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeError = "Escribe ELIMINAR y marca la casilla para confirmar."
                    )
                }
            } catch (e: SessionNotActiveException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeError = e.message ?: "No hay ninguna sesión activa."
                    )
                }
            } catch (e: NotAccountOwnerException) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeError = e.message ?: "Solo puedes eliminar tu propia cuenta."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeError = e.message ?: "Error inesperado al eliminar la cuenta."
                    )
                }
            }
        }
    }

    class Factory(
        private val cuentaServicio: CuentaServicio
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EliminarCuentaViewModel(cuentaServicio) as T
        }
    }
}