package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo

/**
 * Doble en memoria de [RutaRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el GIVEN prepare la conexión y la
 * preferencia de vehículo por defecto, y el THEN verifique que la preferencia
 * o la ruta quedan guardadas o que un error no las persiste.
 */
class InMemoryRutaRepo : RutaRepo {

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Preferencia de vehículo por defecto guardada (la consulta el servicio). */
    var vehiculoPorDefecto: Vehiculo? = null

    /** Preferencia de modo de transporte por defecto: "coche"/"a_pie"/"bicicleta" (HU27). */
    var modoMovilidadPorDefecto: String? = null

    /** Preferencia de tipo de ruta por defecto guardada (HU28). */
    var tipoRutaPorDefecto: String? = null

    /** Rutas guardadas del usuario (las verifica el THEN) (HU22). */
    val rutasGuardadas = mutableListOf<RutaGuardada>()

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun guardarVehiculoPorDefecto(vehiculo: Vehiculo): Boolean {
        vehiculoPorDefecto = vehiculo
        return true
    }

    override suspend fun consultarVehiculoPorDefecto(): Vehiculo? = vehiculoPorDefecto

    override suspend fun guardarModoMovilidadPorDefecto(modo: String): Boolean {
        modoMovilidadPorDefecto = modo
        return true
    }

    override suspend fun consultarModoMovilidadPorDefecto(): String? = modoMovilidadPorDefecto

    override suspend fun guardarTipoRutaPorDefecto(tipo: String): Boolean {
        tipoRutaPorDefecto = tipo
        return true
    }

    override suspend fun consultarTipoRutaPorDefecto(): String? = tipoRutaPorDefecto

    override suspend fun guardarRuta(rutaGuardada: RutaGuardada): Boolean {
        rutasGuardadas.add(rutaGuardada)
        return true
    }

    override suspend fun consultarRutasGuardadas(): List<RutaGuardada> = rutasGuardadas

    override suspend fun eliminarRuta(nombre: String): Boolean {
        return rutasGuardadas.removeAll { it.nombre == nombre }
    }

    override suspend fun consultarRuta(nombre: String): RutaGuardada? {
        return rutasGuardadas.find { it.nombre == nombre }
    }
}
