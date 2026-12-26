package com.example.paradigmasdesoftware.repositorio

/**
 * Doble en memoria de [FavoritoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la conexión y el bloque
 * THEN verifique qué elementos quedaron marcados como favoritos.
 */
class InMemoryFavoritoRepo : FavoritoRepo {

    /** Estado real de la conexión con la BBDD (HU26-E02). */
    var conexionDisponible = true

    /** Favoritos marcados: pares (tipo, identificador del elemento). */
    val favoritos = mutableSetOf<Pair<String, String>>()

    override suspend fun marcarFavorito(tipo: String, idElemento: String): Boolean {
        favoritos.add(tipo to idElemento)
        return true
    }

    override suspend fun desmarcarFavorito(tipo: String, idElemento: String): Boolean {
        return favoritos.remove(tipo to idElemento)
    }

    override suspend fun esFavorito(tipo: String, idElemento: String): Boolean =
        (tipo to idElemento) in favoritos

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
