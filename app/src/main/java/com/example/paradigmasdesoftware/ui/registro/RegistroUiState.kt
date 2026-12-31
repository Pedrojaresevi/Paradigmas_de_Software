package com.example.paradigmasdesoftware.ui.registro

import com.example.paradigmasdesoftware.modelo.Usuario

data class RegistroUiState(
    val email: String = "",
    val contraseña: String = "",
    val confirmarContraseña: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val usuarioRegistrado: Usuario? = null
)