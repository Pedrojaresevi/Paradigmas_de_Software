package com.example.paradigmasdesoftware.ui.cuenta

enum class PasoEliminarCuenta {
    CUENTA_Y_AJUSTES,
    ADVERTENCIA,
    CONFIRMAR_ELIMINACION,
    CUENTA_ELIMINADA
}

data class EliminarCuentaUiState(
    val paso: PasoEliminarCuenta = PasoEliminarCuenta.CUENTA_Y_AJUSTES,
    val nombreUsuario: String = "Ana Martínez",
    val email: String = "ana@ejemplo.com",
    val textoConfirmacion: String = "",
    val entiendePermanencia: Boolean = false,
    val cargando: Boolean = false,
    val mensajeError: String? = null
) {
    val iniciales: String
        get() {
            val partes = nombreUsuario.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                partes.size >= 2 -> "${partes[0].first()}${partes[1].first()}".uppercase()
                partes.size == 1 -> partes[0].take(2).uppercase()
                else -> email.trim().take(2).uppercase().ifEmpty { "AM" }
            }
        }

    val confirmacionCompleta: Boolean
        get() = textoConfirmacion.trim() == "ELIMINAR" && entiendePermanencia
}