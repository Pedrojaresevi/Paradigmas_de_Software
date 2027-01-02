package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Estados de la pantalla de listado de lugares (HU08).
 */
sealed interface LugaresListaUiState {
    /** Cargando la lista (skeleton). */
    data class Cargando(val esInicial: Boolean = true) : LugaresListaUiState

    /** Lista cargada con datos (puede ser vacía). */
    data class ConDatos(
        val lugares: List<LugarInteres>,
        val query: String = "",
        val filtroActivo: String? = null
    ) : LugaresListaUiState

    /** Error de conexión / sin sesión. */
    data class Error(
        val mensaje: String,
        val esErrorConexion: Boolean = true
    ) : LugaresListaUiState

    /** Estado vacío (sin lugares guardados y sin filtro). */
    object Vacio : LugaresListaUiState
}
