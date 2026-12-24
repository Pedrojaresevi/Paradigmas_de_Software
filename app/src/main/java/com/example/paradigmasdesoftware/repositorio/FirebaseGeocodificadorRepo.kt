package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Coordenadas

/**
 * Implementación real contra la API de geocoding del proveedor de mapas.
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseGeocodificadorRepo : GeocodificadorRepo {

    override suspend fun geocodificar(toponimo: String): Coordenadas? {
        // TODO ATDD: implementar con la API de geocoding en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
