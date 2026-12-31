package com.example.paradigmasdesoftware.ui.login

import com.example.paradigmasdesoftware.modelo.Usuario

data class LoginUiState(
    val email: String = "",
    val contraseña: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val usuarioAutenticado: Usuario? = null
)