package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Estado observable de la pantalla de edición de un lugar (HU10).
 *
 * Patrón MVVM: la View solo dibuja este estado y avisa de las acciones;
 * las reglas de negocio viven en [EditarLugarViewModel] y en el servicio.
 */
data class EditarLugarUiState(
    val nombre: String = "",
    val descripcion: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val errorNombre: String? = null,
    val errorLatitud: String? = null,
    val errorLongitud: String? = null,
    val mensajeError: String? = null,
    val guardando: Boolean = false,
    val lugarGuardado: Boolean = false,
    val lugarOriginal: LugarInteres? = null
) {
    /** true si algún campo tiene error visible. */
    val hayErroresDeCampo: Boolean
        get() = errorNombre != null || errorLatitud != null || errorLongitud != null

    /** true si el formulario está listo para guardar (sin errores de campo). */
    val formularioValido: Boolean
        get() = nombre.isNotBlank() &&
                errorLatitud == null && errorLongitud == null &&
                latitud.toDoubleOrNull() != null &&
                longitud.toDoubleOrNull() != null &&
                !guardando
}
