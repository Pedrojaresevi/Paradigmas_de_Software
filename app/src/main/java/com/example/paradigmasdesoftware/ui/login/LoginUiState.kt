package com.example.paradigmasdesoftware.ui.autenticacion

data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val claveVisible: Boolean = false,
    val procesando: Boolean = false,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val correoAutenticado: String? = null
)