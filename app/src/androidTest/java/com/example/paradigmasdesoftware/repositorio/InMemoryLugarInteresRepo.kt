package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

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

    /** Lugares almacenados: nombre -> lugar de interés. */
    val lugares = mutableMapOf<String, LugarInteres>()

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    override suspend fun darAltaLugar(lugar: LugarInteres): Boolean {
        lugares[lugar.nombre] = lugar
        return true
    }

    override suspend fun listarLugares(): List<LugarInteres> = lugares.values.toList()

    override suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        return lugares.remove(lugar.nombre) != null
    }

    override suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        if (!lugares.containsKey(lugar.nombre)) return false
        lugares[lugar.nombre] = lugar
        return true
    }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
