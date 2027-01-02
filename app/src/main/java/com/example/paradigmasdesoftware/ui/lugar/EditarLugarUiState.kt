package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Pasos del flujo de edición de un lugar de interés (HU10, Figma 1:237 → 1:84 → 1:2).
 */
enum class PasoEdicion(val numero: Int) {
    /** Paso 1 de 3: formulario con los datos actuales editables. */
    FORMULARIO(1),

    /** Paso 2 de 3: revisión de la nueva ubicación en mapa dinámico real. */
    REVISION_UBICACION(2),

    /** Paso 3 de 3: confirmación de cambios guardados. */
    EXITO(3)
}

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
    val paso: PasoEdicion = PasoEdicion.FORMULARIO,
    val lugarOriginal: LugarInteres? = null
) {
    /** true si algún campo tiene error visible. */
    val hayErroresDeCampo: Boolean
        get() = errorNombre != null || errorLatitud != null || errorLongitud != null

    /** true si el usuario ha modificado algún campo respecto al lugar original. */
    val hayCambios: Boolean
        get() {
            val orig = lugarOriginal ?: return false
            return nombre.trim() != orig.nombre ||
                descripcion != orig.descripcion ||
                latitud.trim().toDoubleOrNull() != orig.latitud ||
                longitud.trim().toDoubleOrNull() != orig.longitud
        }

    /** true si las coordenadas han cambiado respecto al lugar original. */
    val ubicacionModificada: Boolean
        get() {
            val orig = lugarOriginal ?: return false
            val nuevaLat = latitud.trim().toDoubleOrNull() ?: return false
            val nuevaLon = longitud.trim().toDoubleOrNull() ?: return false
            return nuevaLat != orig.latitud || nuevaLon != orig.longitud
        }

    /** true si el formulario está listo para avanzar/guardar (sin errores de campo). */
    val formularioValido: Boolean
        get() = nombre.isNotBlank() &&
                errorLatitud == null && errorLongitud == null &&
                latitud.trim().toDoubleOrNull() != null &&
                longitud.trim().toDoubleOrNull() != null &&
                !guardando
}
