package com.example.paradigmasdesoftware.modelo

/**
 * Estado de la aplicación tal y como quedó en la última sesión (HU31 y HU32):
 * sus CONTENIDOS (lugares, vehículos y rutas del usuario), su ASPECTO
 * (tema visual) y QUIÉN tenía la sesión abierta.
 *
 * Es un paquete real, no una bandera: al volver a abrir la app se compara lo
 * restaurado con lo guardado para que sea idéntico.
 */
data class EstadoAplicacion(
    /** Aspecto visual de la interfaz: "claro" u "oscuro". */
    val aspecto: String = "claro",
    /** Lugares de interés que se estaban mostrando. */
    val lugares: List<LugarInteres> = emptyList(),
    /** Vehículos dados de alta en ese momento. */
    val vehiculos: List<Vehiculo> = emptyList(),
    /** Rutas guardadas en el historial. */
    val rutas: List<RutaGuardada> = emptyList(),
    /** Email del usuario que tenía la sesión abierta (HU32). */
    val emailSesion: String? = null
)
