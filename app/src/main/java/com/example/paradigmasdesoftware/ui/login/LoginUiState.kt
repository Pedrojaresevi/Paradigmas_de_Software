package com.example.paradigmasdesoftware.ui.login

import com.example.paradigmasdesoftware.modelo.Usuario

enum class PasoLogin {
    INICIAR_SESION,
    CREDENCIALES_INCORRECTAS,
    RECUPERAR_CONTRASENA,
    INSTRUCCIONES_ENVIADAS,
    INICIO_NEXO
}

data class LoginUiState(
    val paso: PasoLogin = PasoLogin.INICIAR_SESION,
    val email: String = "",
    val contraseña: String = "",
    val passwordVisible: Boolean = false,
    val recordarSesion: Boolean = true,
    val emailRecuperacion: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val mensajeError: String? = null,
    val errorRecuperacion: String? = null,
    val cargando: Boolean = false,
    val usuarioAutenticado: Usuario? = null
) {
    val emailMostrar: String
        get() = (usuarioAutenticado?.email ?: email).trim().ifBlank { "ana@ejemplo.com" }

    val emailRecuperacionMostrar: String
        get() = emailRecuperacion.trim().ifBlank { emailMostrar }

    val nombreCorto: String
        get() = emailMostrar
            .substringBefore("@")
            .substringBefore(".")
            .replaceFirstChar { it.uppercase() }
            .ifBlank { "Ana" }

    val iniciales: String
        get() {
            val base = emailMostrar.substringBefore("@")
                .replace('.', ' ')
                .replace('_', ' ')
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
            return when {
                base.size >= 2 -> "${base[0].first()}${base[1].first()}".uppercase()
                base.size == 1 -> base[0].take(2).uppercase()
                else -> "AM"
            }
        }
}