package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Pasos del flujo de alta por clic en el mapa (HU11), en el orden exacto de
 * los frames del diseño de Figma.
 */
enum class PasoAltaClicMapa {
    /** Frame "Elegir marcar en el mapa": selector del método de alta. */
    ELEGIR_METODO,

    /** Frame "Seleccionar ubicación en el mapa": tocar el mapa para marcar. */
    SELECCIONAR_UBICACION,

    /** Frame "Ajustar ubicación marcada": marcador y coordenadas elegidas. */
    AJUSTAR_UBICACION,

    /** Frame "Completar datos del lugar": nombre y descripción. */
    COMPLETAR_DATOS,

    /** Frame "Detalle del lugar creado desde el mapa": confirmación. */
    EXITO
}

/**
 * Estado observable del flujo HU11.
 *
 * Patrón MVVM: la View solo dibuja este estado y envía eventos; las reglas de
 * negocio (validación, persistencia, sesión) viven en
 * [AltaLugarClicMapaViewModel].
 *
 * @param centroMapa coordenadas solicitadas para mover la cámara; se empareja
 *        con [solicitudCamara] (testigo incremental) para que un mismo punto
 *        pueda pedirse más de una vez sin pelearse con el paneo del usuario.
 */
data class AltaLugarClicMapaUiState(
    val paso: PasoAltaClicMapa = PasoAltaClicMapa.ELEGIR_METODO,
    val coordenadas: Coordenadas? = null,
    val centroMapa: Coordenadas? = null,
    val solicitudCamara: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val errorNombre: String? = null,
    val mensajeError: String? = null,
    val cargando: Boolean = false,
    val lugarCreado: LugarInteres? = null
) {
    /** Número de paso que muestra la cabecera ("Paso N de 3"). */
    val pasoNumerico: Int
        get() = when (paso) {
            PasoAltaClicMapa.ELEGIR_METODO,
            PasoAltaClicMapa.SELECCIONAR_UBICACION -> 1

            PasoAltaClicMapa.AJUSTAR_UBICACION,
            PasoAltaClicMapa.COMPLETAR_DATOS -> 2

            PasoAltaClicMapa.EXITO -> 3
        }

    /**
     * Coordenadas como las muestra Figma: cuatro decimales y el signo menos
     * con el glifo tipográfico «−» (U+2212), no el guion normal.
     */
    val coordenadasFormateadas: String
        get() = coordenadas?.let { formatear(it.latitud, it.longitud) } ?: ""
}

/** Formatea una coordenada al estilo de los mockups (p. ej. 40.4158, −3.7147). */
internal fun formatear(latitud: Double, longitud: Double): String =
    "${redondearCuatro(latitud)}, ${redondearCuatro(longitud)}".replace("-", "−")

private fun redondearCuatro(valor: Double): String =
    String.format(java.util.Locale.US, "%.4f", valor)
