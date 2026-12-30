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

    // ---------------------------------------------------------------------
    // Preferencias por defecto (HU27 y HU28).
    // Son DATOS DEL USUARIO: cada operación lleva su email, de modo que dos
    // cuentas jamás comparten vehículo, modo de transporte ni tipo de ruta.
    // El servicio pasa siempre el email de autenticacionRepo.obtenerUsuarioActual().
    // ---------------------------------------------------------------------

    /** Persiste el vehículo por defecto del usuario indicado (HU27). */
    suspend fun guardarVehiculoPorDefecto(emailUsuario: String, vehiculo: Vehiculo): Boolean

    /** Consulta: vehículo por defecto de ese usuario o null si no tiene preferencia (HU27). */
    suspend fun consultarVehiculoPorDefecto(emailUsuario: String): Vehiculo?

    /**
     * Persiste el modo de transporte por defecto del usuario indicado cuando
     * no es un vehículo concreto: "coche", "a_pie" o "bicicleta" (HU27).
     */
    suspend fun guardarModoMovilidadPorDefecto(emailUsuario: String, modo: String): Boolean

    /** Consulta: modo de transporte por defecto de ese usuario o null (HU27). */
    suspend fun consultarModoMovilidadPorDefecto(emailUsuario: String): String?

    /** Persiste el tipo de ruta por defecto del usuario: "rapida", "corta" o "economica" (HU28). */
    suspend fun guardarTipoRutaPorDefecto(emailUsuario: String, tipo: String): Boolean

    /** Consulta: tipo de ruta por defecto de ese usuario o null si no hay preferencia (HU28). */
    suspend fun consultarTipoRutaPorDefecto(emailUsuario: String): String?

    /**
     * Borra TODAS las preferencias por defecto del usuario indicado (HU27 y
     * HU28): vehículo, modo de transporte y tipo de ruta. Se usa al eliminar
     * la cuenta (HU04-E01: "todos sus datos asociados") y al reetiquetar los
     * datos cuando el usuario cambia su correo (HU05-E01), de modo que no
     * queda ninguna preferencia huérfana bajo el correo viejo.
     */
    suspend fun limpiarPreferencias(emailUsuario: String)

    /** Persiste una ruta calculada con su nombre para consultarla más adelante (HU22). */
    suspend fun guardarRuta(rutaGuardada: RutaGuardada): Boolean

    /**
     * Consulta: devuelve TODAS las rutas persistidas, de TODOS los usuarios
     * (el doble en memoria no filtra). El filtrado por propietario es
     * responsabilidad del SERVICIO: la HU23 lista solo las del usuario
     * actual y las HU24/HU25 comprueban la propiedad antes de operar.
     */
    suspend fun consultarRutasGuardadas(): List<RutaGuardada>

    /**
     * Elimina del historial la ruta con el nombre indicado DEL USUARIO
     * indicado (HU24). El email no es opcional: sin él, dos cuentas con una
     * ruta homónima se pisarían (borrar la de Ana borraría también la de
     * Pedro). Si la ruta no existe de ese usuario, devuelve false.
     */
    suspend fun eliminarRuta(emailUsuario: String, nombre: String): Boolean

    /**
     * Consulta: la ruta con ese nombre DEL USUARIO indicado o null si ese
     * usuario no la tiene (HU25). Devolver null NO distingue "no existe" de
     * "es de otra persona": esa distinción la hace el SERVICIO consultando
     * [consultarRutasGuardadas] y comparando el emailUsuario (para poder
     * lanzar NotAccountOwnerException en lugar de un silencioso null).
     */
    suspend fun consultarRuta(emailUsuario: String, nombre: String): RutaGuardada?
}
