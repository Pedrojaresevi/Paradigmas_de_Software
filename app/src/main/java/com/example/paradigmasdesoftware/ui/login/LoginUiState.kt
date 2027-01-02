package com.example.paradigmasdesoftware.ui.login

/**
 * Estado observable de la pantalla de inicio de sesión.
 *
 * Patrón MVVM: la View solo dibuja este estado y avisa de las acciones; la
 * validación de formato y las reglas de negocio viven en [LoginViewModel].
 */
data class LoginUiState(
    val email: String = "",
    val contraseña: String = "",
    val errorEmail: String? = null,
    val errorContraseña: String? = null,
    val mensajeError: String? = null,
    val cargando: Boolean = false,
    /** true cuando Firebase confirma la sesión (la vista navega al inicio). */
    val sesionIniciada: Boolean = false
)
