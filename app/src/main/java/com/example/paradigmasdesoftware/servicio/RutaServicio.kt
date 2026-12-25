package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.RutaRepo

/**
 * SUT (System Under Test) de la gestión de rutas.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 *
 * Nota: la HU17 (selección del tipo de combustible del vehículo) vive en
 * [VehiculoServicio], porque el combustible es un atributo del vehículo.
 */
class RutaServicio(
    private val rutaRepo: RutaRepo
) {
    suspend fun establecerVehiculoPorDefecto(vehiculo: Vehiculo?): Boolean {
        // TODO ATDD (HU27):
        //   El servicio valida internamente la selección y la conexión
        //   (la sesión NO se valida: no aparece en los escenarios de la HU27)
        //   HU27-E02 -> InvalidVehicleDataException (si vehiculo == null o matrícula vacía)
        //   HU27-E03 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU27-E01 -> devolver rutaRepo.guardarVehiculoPorDefecto(vehiculo)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
