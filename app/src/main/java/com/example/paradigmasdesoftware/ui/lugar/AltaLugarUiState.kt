package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Pasos del flujo de alta de un lugar de interés (HU06).
 * Coinciden con el "Paso X de 3" del diseño de Figma.
 */
enum class PasoAltaLugar {
    /** Paso 1: formulario con nombre, descripción y coordenadas. */
    FORMULARIO,

    /** Paso 2: previsualización de la ubicación antes de guardar. */
    PREVISUALIZACION,

    /** Paso 3: confirmación de que el lugar ya está guardado. */
    EXITO
}

/**
 * Estado observable de la pantalla de alta de lugar (HU06).
 *
 * Patrón MVVM: la View solo dibuja este estado y avisa de las acciones del
 * usuario; las reglas de negocio viven en [AltaLugarViewModel] y en el
 * servicio (SUT).
 */
data class AltaLugarUiState(
    val paso: PasoAltaLugar = PasoAltaLugar.FORMULARIO,
    val nombre: String = "",
    val descripcion: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val errorNombre: String? = null,
    val errorLatitud: String? = null,
    val errorLongitud: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false,
    val lugarCreado: LugarInteres? = null
) {
    /** true si algún campo del formulario tiene error visible. */
    val hayErroresDeCampo: Boolean
        get() = errorNombre != null || errorLatitud != null || errorLongitud != null
}
