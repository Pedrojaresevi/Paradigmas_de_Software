package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Estados de la pantalla de listado de lugares (HU08 / HU09).
 */
sealed interface LugaresListaUiState {
    /** Cargando la lista. */
    data class Cargando(val esInicial: Boolean = true) : LugaresListaUiState

    /** Lista cargada con datos (puede ser vacía si un filtro no coincide). */
    data class ConDatos(
        val lugares: List<LugarInteres>,
        val query: String = "",
        val filtroActivo: String? = null,
        val mensajeEstado: String? = null
    ) : LugaresListaUiState

    /** Error de conexión / sin sesión. */
    data class Error(
        val mensaje: String,
        val esErrorConexion: Boolean = true
    ) : LugaresListaUiState

    /** Estado vacío (sin lugares guardados y sin filtro). */
    data class Vacio(val mensajeEstado: String? = null) : LugaresListaUiState
}
