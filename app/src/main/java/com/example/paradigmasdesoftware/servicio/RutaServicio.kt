package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.RutaRepo

/**
 * SUT (System Under Test) de la HU17: cálculo del precio de la ruta
 * según el tipo de combustible empleado.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class RutaServicio(
    private val rutaRepo: RutaRepo
) {
    suspend fun calcularPrecioRuta(tipoCombustible: String, distanciaKm: Double): Double {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   distanciaKm son datos reales de la ruta (no un booleano de control);
        //   el servicio valida el tipo de combustible, la disponibilidad de la
        //   ruta y la conexión internamente
        //   HU17-E02 → InvalidFuelTypeException
        //   HU17-E03 → RouteNotAvailableException
        //   HU17-E04 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun invertirRuta(): Boolean {
        // TODO ATDD (HU27):
        //   El servicio comprueba internamente los puntos y la conexión
        //   HU27-E04 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU27-E02 -> RoutePointsNotDefinedException (si origen o destino es null)
        //   HU27-E03 -> RouteNotAvailableException (si !rutaRepo.hayRutaInversa())
        //   HU27-E01 -> guardarPuntos(destino, origen) intercambiados y devolver true
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
