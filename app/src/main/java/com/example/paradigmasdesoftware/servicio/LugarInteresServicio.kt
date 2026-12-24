package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo

/**
 * SUT (System Under Test) de la HU06: alta de un lugar de interés por
 * coordenadas. Contiene la lógica de negocio (validación de coordenadas y
 * control de sesión); el repositorio solo persiste.
 *
 * Comprueba el estado REAL de la sesión a través de [AutenticacionRepo],
 * nunca a través de booleanos del cliente.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class LugarInteresServicio(
    private val lugarInteresRepo: LugarInteresRepo,
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun darAltaPorCoordenadas(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double
    ): LugarInteres {
        // TODO ATDD (HU06):
        //   HU06-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU06-E02 -> InvalidCoordinatesException (si latitud !in -90.0..90.0 || longitud !in -180.0..180.0)
        //   HU06-E01 -> crear LugarInteres, guardarlo en lugarInteresRepo y devolverlo
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
