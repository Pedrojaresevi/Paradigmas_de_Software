package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Contrato de persistencia de rutas (patrón Repository).
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación.
 *
 * IMPORTANTE: este repositorio solo expone consultas y operaciones de guardado;
 * las operaciones que falten se añadirán con las historias que las requieran.
 */
interface RutaRepo {
    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean

    /** Persiste el vehículo por defecto elegido para futuros cálculos (HU27). */
    suspend fun guardarVehiculoPorDefecto(vehiculo: Vehiculo): Boolean

    /** Consulta: devuelve el vehículo por defecto o null si no hay preferencia (HU27). */
    suspend fun consultarVehiculoPorDefecto(): Vehiculo?

    /**
     * Persiste el modo de transporte por defecto cuando no es un vehículo
     * concreto: "coche", "a_pie" o "bicicleta" (HU27).
     */
    suspend fun guardarModoMovilidadPorDefecto(modo: String): Boolean

    /** Consulta: devuelve el modo de transporte por defecto o null (HU27). */
    suspend fun consultarModoMovilidadPorDefecto(): String?

    /** Persiste el tipo de ruta por defecto: "rapida", "corta" o "economica" (HU28). */
    suspend fun guardarTipoRutaPorDefecto(tipo: String): Boolean

    /** Consulta: devuelve el tipo de ruta por defecto o null si no hay preferencia (HU28). */
    suspend fun consultarTipoRutaPorDefecto(): String?

    /** Persiste una ruta calculada con su nombre para consultarla más adelante (HU22). */
    suspend fun guardarRuta(rutaGuardada: RutaGuardada): Boolean

    /** Consulta: devuelve todas las rutas guardadas del usuario (HU23). */
    suspend fun consultarRutasGuardadas(): List<RutaGuardada>

    /** Elimina del historial la ruta guardada con el nombre indicado (HU24). */
    suspend fun eliminarRuta(nombre: String): Boolean

    /** Consulta: devuelve la ruta guardada con el nombre indicado o null si no existe (HU25). */
    suspend fun consultarRuta(nombre: String): RutaGuardada?
}
