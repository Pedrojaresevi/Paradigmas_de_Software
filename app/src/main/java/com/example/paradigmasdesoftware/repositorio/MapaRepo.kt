package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato con el proveedor externo de cartografía (servicio de mapas).
 * Permite intercambiar la implementación real (API de mapas) por un doble en
 * memoria en las pruebas de aceptación (patrón Repository).
 *
 * Solo consulta el estado REAL del servicio: los marcadores a mostrar se
 * obtienen de [LugarInteresRepo], que es donde se persisten los lugares.
 */
interface MapaRepo {
    /** Consulta: el servicio comprueba si el proveedor de mapas responde. */
    suspend fun hayDisponible(): Boolean
}
