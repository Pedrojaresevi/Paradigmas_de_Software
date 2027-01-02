package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del listado y eliminación de lugares de interés (HU08 y HU09).
 *
 * Patrón MVVM: expone [LugaresListaUiState] y traduce las excepciones
 * del dominio; delega las operaciones en [LugarInteresServicio] (SUT).
 */
class LugaresListaViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo
) : ViewModel() {

    companion object {
        const val MSG_SESION = "Debes iniciar sesión para ver tus lugares."
        const val MSG_SIN_CONEXION = "No hay conexión con la base de datos. Inténtalo de nuevo."
        const val MSG_ERROR_GENERICO = "No se ha podido cargar la lista. Inténtalo de nuevo."
        const val MSG_ELIMINADO = "Lugar eliminado correctamente."
        const val MSG_ERROR_ELIMINAR = "No se ha podido eliminar el lugar. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow<LugaresListaUiState>(LugaresListaUiState.Cargando())
    val uiState: StateFlow<LugaresListaUiState> = _uiState.asStateFlow()

    /** Caché local para filtrado instantáneo sin parpadeos al escribir. */
    private var todosLosLugares: List<LugarInteres> = emptyList()
    private var queryActual: String = ""

    /** Carga inicial o recarga completa desde el servicio. */
    fun cargar(mensajeEstado: String? = null) {
        val mensajePreservado = mensajeEstado ?: when (val actual = _uiState.value) {
            is LugaresListaUiState.ConDatos -> actual.mensajeEstado
            is LugaresListaUiState.Vacio -> actual.mensajeEstado
            else -> null
        }
        _uiState.update { LugaresListaUiState.Cargando(esInicial = todosLosLugares.isEmpty()) }
        viewModelScope.launch { ejecutarCarga(query = queryActual, mensajeEstado = mensajePreservado) }
    }

    /** Filtra instantáneamente por nombre o descripción. */
    fun buscar(query: String) {
        queryActual = query
        aplicarFiltroLocal(query = query, mensajeEstado = null)
    }

    /** Limpia el filtro y vuelve a la lista completa. */
    fun limpiarFiltro() {
        queryActual = ""
        aplicarFiltroLocal(query = "", mensajeEstado = null)
    }

    /** Elimina un lugar (HU09) y actualiza la lista. */
    fun eliminarLugar(lugar: LugarInteres, onExito: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                lugarInteresServicio.eliminarLugar(lugar)
                todosLosLugares = todosLosLugares.filterNot {
                    it.nombre == lugar.nombre && it.emailUsuario == lugar.emailUsuario
                }
                aplicarFiltroLocal(query = queryActual, mensajeEstado = MSG_ELIMINADO)
                onExito?.invoke()
            } catch (sesion: SessionNotActiveException) {
                _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SESION, esErrorConexion = false) }
            } catch (conexion: NoConnectionException) {
                _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SIN_CONEXION, esErrorConexion = true) }
            } catch (error: Exception) {
                _uiState.update { LugaresListaUiState.Error(mensaje = MSG_ERROR_ELIMINAR, esErrorConexion = false) }
            }
        }
    }

    /** Descarta el banner informativo (p. ej. "Lugar eliminado"). */
    fun descartarMensaje() {
        _uiState.update { estado ->
            when (estado) {
                is LugaresListaUiState.ConDatos -> estado.copy(mensajeEstado = null)
                is LugaresListaUiState.Vacio -> estado.copy(mensajeEstado = null)
                else -> estado
            }
        }
    }

    private suspend fun ejecutarCarga(query: String, mensajeEstado: String?) {
        try {
            todosLosLugares = lugarInteresServicio.listarLugares()
            aplicarFiltroLocal(query = query, mensajeEstado = mensajeEstado)
        } catch (sesion: SessionNotActiveException) {
            _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SESION, esErrorConexion = false) }
        } catch (conexion: NoConnectionException) {
            _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SIN_CONEXION, esErrorConexion = true) }
        } catch (pendiente: NotImplementedError) {
            _uiState.update {
                LugaresListaUiState.Error(
                    mensaje = "El listado real aún no está disponible: el repositorio sigue en fase roja.",
                    esErrorConexion = false
                )
            }
        } catch (error: Exception) {
            _uiState.update { LugaresListaUiState.Error(mensaje = MSG_ERROR_GENERICO, esErrorConexion = false) }
        }
    }

    private fun aplicarFiltroLocal(query: String, mensajeEstado: String?) {
        val q = query.trim()
        val filtrados = if (q.isBlank()) {
            todosLosLugares
        } else {
            todosLosLugares.filter { lugar ->
                lugar.nombre.contains(q, ignoreCase = true) ||
                    lugar.descripcion.contains(q, ignoreCase = true)
            }
        }

        val nuevoEstado = when {
            todosLosLugares.isEmpty() && q.isBlank() -> LugaresListaUiState.Vacio(mensajeEstado = mensajeEstado)
            else -> LugaresListaUiState.ConDatos(
                lugares = filtrados,
                query = query,
                filtroActivo = if (q.isBlank()) null else q,
                mensajeEstado = mensajeEstado
            )
        }
        _uiState.update { nuevoEstado }
    }

    /** Fábrica: inyecta servicio (Facade) y repo de sesión. */
    class Factory(
        private val lugarInteresServicio: LugarInteresServicio,
        private val autenticacionRepo: AutenticacionRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LugaresListaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return LugaresListaViewModel(lugarInteresServicio, autenticacionRepo) as T
        }
    }
}
