package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Clave de [InMemoryLugarInteresRepo.lugares]: el lugar de un usuario vive
 * bajo SU correo + su nombre. Sin el correo en la clave, dos personas con un
 * lugar homónimo ("Casa") se pisarían y solo cabería uno.
 */
fun claveLugar(emailUsuario: String, nombre: String): String = "$emailUsuario|$nombre"

/**
 * Doble en memoria de [LugarInteresRepo] para ejecutar las pruebas de
 * aceptación de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare los lugares y el bloque
 * THEN verifique que un error no altera el repositorio.
 *
 * Solo persiste: la validación de las coordenadas es responsabilidad del
 * servicio (SUT), no del repositorio.
 */
class InMemoryLugarInteresRepo : LugarInteresRepo {

    /** Lugares almacenados: [claveLugar] (correo|nombre) -> lugar de interés. */
    val lugares = mutableMapOf<String, LugarInteres>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun darAltaLugar(lugar: LugarInteres): Boolean {
        lugares[claveLugar(lugar.emailUsuario, lugar.nombre)] = lugar
        return true
    }

    override suspend fun listarLugares(): List<LugarInteres> = lugares.values.toList()

    override suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        return lugares.remove(claveLugar(lugar.emailUsuario, lugar.nombre)) != null
    }

    override suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        val clave = claveLugar(lugar.emailUsuario, lugar.nombre)
        if (!lugares.containsKey(clave)) return false
        lugares[clave] = lugar
        return true
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
