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

    // Preferencias por defecto, GUARDADAS POR USUARIO (HU27 y HU28):
    // email -> preferencia. Dos cuentas nunca comparten su configuración.
    val vehiculosPorDefecto = mutableMapOf<String, Vehiculo>()
    val modosMovilidadPorDefecto = mutableMapOf<String, String>()
    val tiposRutaPorDefecto = mutableMapOf<String, String>()

    /** Rutas guardadas de TODOS los usuarios (el filtrado por propietario
     *  lo hace el servicio) (HU22, HU23). */
    val rutasGuardadas = mutableListOf<RutaGuardada>()

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun guardarVehiculoPorDefecto(emailUsuario: String, vehiculo: Vehiculo): Boolean {
        vehiculosPorDefecto[emailUsuario] = vehiculo
        return true
    }

    override suspend fun consultarVehiculoPorDefecto(emailUsuario: String): Vehiculo? =
        vehiculosPorDefecto[emailUsuario]

    override suspend fun guardarModoMovilidadPorDefecto(emailUsuario: String, modo: String): Boolean {
        modosMovilidadPorDefecto[emailUsuario] = modo
        return true
    }

    override suspend fun consultarModoMovilidadPorDefecto(emailUsuario: String): String? =
        modosMovilidadPorDefecto[emailUsuario]

    override suspend fun guardarTipoRutaPorDefecto(emailUsuario: String, tipo: String): Boolean {
        tiposRutaPorDefecto[emailUsuario] = tipo
        return true
    }

    override suspend fun consultarTipoRutaPorDefecto(emailUsuario: String): String? =
        tiposRutaPorDefecto[emailUsuario]

    override suspend fun limpiarPreferencias(emailUsuario: String) {
        vehiculosPorDefecto.remove(emailUsuario)
        modosMovilidadPorDefecto.remove(emailUsuario)
        tiposRutaPorDefecto.remove(emailUsuario)
    }

    override suspend fun guardarRuta(rutaGuardada: RutaGuardada): Boolean {
        rutasGuardadas.add(rutaGuardada)
        return true
    }

    override suspend fun consultarRutasGuardadas(): List<RutaGuardada> = rutasGuardadas.toList()

    override suspend fun eliminarRuta(emailUsuario: String, nombre: String): Boolean {
        // Solo las rutas de ESTE usuario con ese nombre: una homónima de
        // otra cuenta jamás se elimina (propiedad de los datos, HU04/HU24)
        return rutasGuardadas.removeAll { it.emailUsuario == emailUsuario && it.nombre == nombre }
    }

    override suspend fun consultarRuta(emailUsuario: String, nombre: String): RutaGuardada? {
        return rutasGuardadas.find { it.emailUsuario == emailUsuario && it.nombre == nombre }
    }
}
