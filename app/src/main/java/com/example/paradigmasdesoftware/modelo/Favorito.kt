package com.example.paradigmasdesoftware.modelo

/**
 * Marca de favorito puesta por un usuario sobre un elemento de la aplicación
 * (HU26 y HU29): lugar de interés, vehículo o ruta.
 *
 * Guarda el propietario, para que cada usuario solo vea sus propios
 * favoritos (HU30), y el instante en el que se marcó, para poder ordenarlos
 * por recencia: lo más marcado primero (HU26).
 */
data class Favorito(
    /** Email del usuario propietario de la marca. */
    val emailUsuario: String,
    /** Tipo de elemento marcado: "lugar", "vehiculo" o "ruta". */
    val tipo: String,
    /** Identificador del elemento marcado (nombre, matrícula…). */
    val idElemento: String,
    /** Orden de marcado: cuanto mayor, más reciente es la marca. */
    val marcadoEn: Long = 0L
)
