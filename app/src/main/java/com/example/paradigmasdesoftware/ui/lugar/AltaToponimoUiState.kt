package com.example.paradigmasdesoftware.ui.lugar

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Pasos del flujo de alta por topónimo (HU07). Coinciden con el
 * "Paso X de 3" del diseño de Figma.
 */
enum class PasoAltaToponimo {
    /** Paso 1: formulario de búsqueda (topónimo + provincia/municipio opcional). */
    FORMULARIO,
    /** Paso 2: lista de resultados alternativos cuando no hay coincidencia exacta. */
    RESULTADOS,
    /** Paso 2 (alt): previsualización de la alternativa seleccionada en mapa. */
    PREVISUALIZACION,
    /** Paso 3: confirmación de éxito. */
    EXITO
}

/**
 * Estado observable de la pantalla de alta por topónimo (HU07).
 *
 * Patrón MVVM: la View solo dibuja este estado y avisa de las acciones del
 * usuario; las reglas de negocio viven en [AltaToponimoViewModel] y en el
 * servicio (SUT).
 */
data class AltaToponimoUiState(
    val paso: PasoAltaToponimo = PasoAltaToponimo.FORMULARIO,
    // Paso 1
    val toponimo: String = "",
    val provincia: String = "",
    val municipio: String = "",
    val errorToponimo: String? = null,
    // Paso 2
    val alternativas: List<AlternativaToponimo> = emptyList(),
    val indiceSeleccionado: Int = 0,
    // Paso 2 (previsualización) y Paso 3
    val alternativaSeleccionada: AlternativaToponimo? = null,
    // Errores generales y carga
    val mensajeError: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val lugarCreado: LugarInteres? = null
) {
    /** true si el campo de topónimo está vacío (validación local del paso 1). */
    val toponimoVacio: Boolean = toponimo.trim().isEmpty()

    /** true si hay alguna alternativa para mostrar en paso 2. */
    val hayAlternativas: Boolean = alternativas.isNotEmpty()
}

/**
 * Resultado de geocodificación mostrado como alternativa (Paso 2).
 * El diseño de Figma muestra: nombre, ubicación, descripción, coordenadas.
 */
data class AlternativaToponimo(
    val nombre: String,             // ej. "Mirador de Valdehierro"
    val ubicacion: String,          // ej. "Cercedilla, Madrid"
    val descripcion: String,        // ej. "Sierra de Guadarrama · Cima · 2.008 m"
    val latitud: Double,
    val longitud: Double
)
