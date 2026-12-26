package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta

/**
 * Implementación real contra la API de enrutamiento.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseEnrutamientoRepo : EnrutamientoRepo {
    override suspend fun calcularRuta(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): Ruta? {
        // TODO ATDD (HU18): implementar llamando a la API de rutas en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun calcularRutaOptimizada(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String,
        criterio: String
    ): Ruta? {
        // TODO ATDD (HU21): implementar llamando a la API de rutas en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun calcularRutasAlternativas(
        origen: LugarInteres,
        destino: LugarInteres,
        metodoMovilidad: String
    ): List<Ruta> {
        // TODO ATDD (HU21b): implementar llamando a la API de rutas en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD: implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
