package com.example.paradigmasdesoftware.modelo

data class Vehiculo(
    val id: String = "",
    val matricula: String,
    val marca: String,
    val modelo: String,
    /** Email del usuario propietario del vehículo (aislamiento por usuario). */
    val emailUsuario: String = ""
)
