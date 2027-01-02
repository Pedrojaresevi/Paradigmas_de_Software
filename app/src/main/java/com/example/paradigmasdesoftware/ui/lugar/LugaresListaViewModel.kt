package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del listado de lugares de interés (HU08).
 *
 * Patrón MVVM: expone [LugaresListaUiState] y traduce las excepciones
 * del dominio; delega la consulta en [LugarInteresServicio] (SUT).
 */
class LugaresListaViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo
) : ViewModel() {

    companion object {
        const val MSG_SESION = "Debes iniciar sesión para ver tus lugares."
        const val MSG_SIN_CONEXION = "No hay conexión con la base de datos. Inténtalo de nuevo."
        const val MSG_ERROR_GENERICO = "No se ha podido cargar la lista. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow<LugaresListaUiState>(LugaresListaUiState.Cargando())
    val uiState: StateFlow<LugaresListaUiState> = _uiState.asStateFlow()

    /** Carga inicial o recarga completa (pull-to-refresh). */
    fun cargar() {
        _uiState.update { estado ->
            when (estado) {
                is LugaresListaUiState.Cargando -> estado.copy(esInicial = true)
                else -> LugaresListaUiState.Cargando(esInicial = true)
            }
        }
        viewModelScope.launch { ejecutarCarga(query = "") }
    }

    /** Busca con query de texto (filtro por nombre/ubicación). */
    fun buscar(query: String) {
        _uiState.update { LugaresListaUiState.Cargando(esInicial = false) }
        viewModelScope.launch { ejecutarCarga(query = query.trim()) }
    }

    /** Limpia el filtro y vuelve a la lista completa. */
    fun limpiarFiltro() {
        buscar("")
    }

    private suspend fun ejecutarCarga(query: String) {
        try {
            // La sesión se comprueba dentro del servicio (HU08-E04)
            val lista = lugarInteresServicio.listarLugares()

            // Filtro local por query (el servicio devuelve todos los del usuario)
            val filtrados = if (query.isBlank()) {
                lista
            } else {
                lista.filter { lugar ->
                    lugar.nombre.contains(query, ignoreCase = true) ||
                    lugar.descripcion.contains(query, ignoreCase = true)
                }
            }

            // Determina el estado final
            val nuevoEstado = when {
                filtrados.isEmpty() && query.isBlank() -> LugaresListaUiState.Vacio
                filtrados.isEmpty() -> LugaresListaUiState.ConDatos(
                    lugares = emptyList(),
                    query = query,
                    filtroActivo = query
                )
                else -> LugaresListaUiState.ConDatos(
                    lugares = filtrados,
                    query = query,
                    filtroActivo = if (query.isBlank()) null else query
                )
            }
            _uiState.update { nuevoEstado }

        } catch (sesion: SessionNotActiveException) {
            _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SESION, esErrorConexion = false) }
        } catch (conexion: NoConnectionException) {
            _uiState.update { LugaresListaUiState.Error(mensaje = MSG_SIN_CONEXION, esErrorConexion = true) }
        } catch (pendiente: NotImplementedError) {
            // Fase roja: repositorio real no implementado aún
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
