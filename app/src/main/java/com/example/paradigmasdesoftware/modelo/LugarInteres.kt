package com.example.paradigmasdesoftware.modelo

/**
 * Lugar de interés dado de alta por un usuario (HU06-HU12).
 *
 * @param id identificador persistido; vacío hasta que el repositorio lo asigne.
 * @param nombre nombre visible del lugar.
 * @param latitud grados decimales entre -90 y 90.
 * @param longitud grados decimales entre -180 y 180.
 * @param emailUsuario propietario del lugar (aislamiento por usuario).
 * @param descripcion nota opcional del usuario (campo opcional de la HU06).
 */
data class LugarInteres(
    val id: String = "",
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val emailUsuario: String,
    val descripcion: String = ""
)
