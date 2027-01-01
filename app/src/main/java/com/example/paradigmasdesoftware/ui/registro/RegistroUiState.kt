package com.example.paradigmasdesoftware.ui.registro

import com.example.paradigmasdesoftware.modelo.Usuario

enum class PasoRegistro {
    BIENVENIDA,
    CREAR_CUENTA,
    VERIFICAR_CORREO,
    CODIGO_INVALIDO,
    COMPLETADO
}

data class RegistroUiState(
    val paso: PasoRegistro = PasoRegistro.BIENVENIDA,
    val nombreCompleto: String = "",
    val email: String = "",
    val contraseña: String = "",
    val passwordVisible: Boolean = false,
    val aceptaTerminos: Boolean = true,
    val codigoVerificacion: String = "",
    val segundosReenvio: Int = 42,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val usuarioRegistrado: Usuario? = null
) {
    val iniciales: String
        get() {
            val fuente = nombreCompleto.trim().ifBlank { email.substringBefore("@").replace('.', ' ') }
            val partes = fuente.split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                partes.size >= 2 -> "${partes[0].first()}${partes[1].first()}".uppercase()
                partes.size == 1 -> partes[0].take(2).uppercase()
                else -> "NX"
            }
        }

    val nombreMostrar: String
        get() = nombreCompleto.trim().ifBlank {
            email.substringBefore("@").replaceFirstChar { it.uppercase() }.ifBlank { "Usuario" }
        }

    val emailMostrar: String
        get() = email.trim().ifBlank { "ana@ejemplo.com" }
}