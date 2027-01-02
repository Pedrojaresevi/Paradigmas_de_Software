package com.example.paradigmasdesoftware.ui.perfil

data class PerfilUiState(
    val nombreUsuario: String = "Usuario",
    val email: String = "Sin sesión activa",
    val mostrarConfirmacionCierre: Boolean = false,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val sesionCerrada: Boolean = false,
    val sesionExpirada: Boolean = false
) {
    val iniciales: String
        get() {
            val partes = nombreUsuario.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                partes.size >= 2 -> "${partes[0].first()}${partes[1].first()}".uppercase()
                partes.size == 1 -> partes[0].take(2).uppercase()
                else -> email.trim().take(2).uppercase().ifEmpty { "U" }
            }
        }
}