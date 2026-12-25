package com.example.paradigmasdesoftware.repositorio

/**
 * Doble en memoria de [MapaRepo] para ejecutar las pruebas de aceptación
 * de forma aislada del proveedor de cartografía (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la disponibilidad del
 * servicio de mapas y el THEN verifique el flujo.
 */
class InMemoryMapaRepo : MapaRepo {

    /** Estado real del proveedor de mapas (lo consulta el servicio). */
    var servicioDisponible = true

    override suspend fun hayDisponible(): Boolean = servicioDisponible
}
