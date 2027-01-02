package com.example.paradigmasdesoftware.ui.autenticacion

enum class PasoRegistro {
    FORMULARIO,
    CUENTA_CREADA
}

data class RegistroUiState(
    val paso: PasoRegistro = PasoRegistro.FORMULARIO,
    val email: String = "",
    val contrasena: String = "",
    val confirmarContrasena: String = "",
    val mostrarContrasena: Boolean = false,
    val mostrarConfirmarContrasena: Boolean = false,
    val cargando: Boolean = false,
    val errorEmail: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmarContrasena: String? = null,
    val mensajeErrorGeneral: String? = null,
    val emailRegistrado: String = ""
) {
    val nivelSeguridadContrasena: Int
        get() {
            if (contrasena.isEmpty()) return 0
            var puntos = 0
            if (contrasena.length >= 6) puntos++
            if (contrasena.length >= 8) puntos++
            if (contrasena.any { it.isDigit() } && contrasena.any { it.isLetter() }) puntos++
            return puntos.coerceIn(1, 3)
        }
}