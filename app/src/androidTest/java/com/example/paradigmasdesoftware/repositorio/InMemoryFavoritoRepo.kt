package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.TipoElemento

/**
 * Doble en memoria de [FavoritoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado (favoritos, conexión) para que el bloque GIVEN prepare el
 * marcado de favorito y el bloque THEN verifique que el elemento sale del
 * listado de favoritos o que un error no lo altera.
 */
class InMemoryFavoritoRepo : FavoritoRepo {

    /** Estado real de la conexión (lo consulta el servicio vía hayConexion). */
    var conexionDisponible = true

    /** Listado ordenado de favoritos ("TIPO:id"); el inicio es lo primero. */
    val favoritos = mutableListOf<String>()

    override suspend fun hayConexion(): Boolean = conexionDisponible

    override suspend fun esFavorito(tipo: TipoElemento, id: String): Boolean =
        favoritos.contains(clave(tipo, id))

    override suspend fun desmarcarFavorito(tipo: TipoElemento, id: String): Boolean =
        favoritos.remove(clave(tipo, id))

    /** Helper del GIVEN: marca un elemento como favorito (estado inicial). */
    fun marcarFavorito(tipo: TipoElemento, id: String) {
        val clave = clave(tipo, id)
        if (!favoritos.contains(clave)) {
            favoritos.add(clave)
        }
    }

    private fun clave(tipo: TipoElemento, id: String) = "${tipo.name}:$id"
}
