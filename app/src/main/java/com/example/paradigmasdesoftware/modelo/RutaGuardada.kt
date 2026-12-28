package com.example.paradigmasdesoftware.modelo

/**
 * Ruta calculada guardada en el perfil del usuario con un nombre propio
 * (HU22), para poder visualizarla más adelante.
 */
data class RutaGuardada(
    val nombre: String,
    val ruta: Ruta,
    /** Email del usuario propietario de la ruta guardada (aislamiento por usuario). */
    val emailUsuario: String = ""
)
