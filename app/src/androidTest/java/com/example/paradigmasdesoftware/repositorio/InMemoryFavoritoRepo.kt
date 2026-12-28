package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Favorito

/**
 * Doble en memoria de [FavoritoRepo] para ejecutar las pruebas de aceptación
 * de forma aislada de Firebase (patrón Repository).
 *
 * Expone su estado para que el bloque GIVEN prepare la conexión y el bloque
 * THEN verifique qué elementos quedaron marcados como favoritos, de quién son
 * y en qué orden se marcaron.
 */
class InMemoryFavoritoRepo : FavoritoRepo {

    /** Estado real de la conexión con la BBDD (HU26-E02). */
    var conexionDisponible = true

    /** Favoritos marcados, en el orden en el que se fueron registrando. */
    val favoritos = mutableListOf<Favorito>()

    /** Contador que da a cada marca un orden de recencia sin depender del reloj. */
    private var siguienteMarca = 0L

    override suspend fun marcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean {
        val yaMarcado = favoritos.any {
            it.emailUsuario == emailUsuario && it.tipo == tipo && it.idElemento == idElemento
        }
        if (!yaMarcado) {
            favoritos.add(
                Favorito(
                    emailUsuario = emailUsuario,
                    tipo = tipo,
                    idElemento = idElemento,
                    marcadoEn = siguienteMarca++
                )
            )
        }
        return true
    }

    override suspend fun desmarcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean =
        favoritos.removeAll {
            it.emailUsuario == emailUsuario && it.tipo == tipo && it.idElemento == idElemento
        }

    override suspend fun esFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean =
        favoritos.any {
            it.emailUsuario == emailUsuario && it.tipo == tipo && it.idElemento == idElemento
        }

    override suspend fun listarFavoritos(emailUsuario: String): List<Favorito> =
        favoritos
            .filter { it.emailUsuario == emailUsuario }
            .sortedByDescending { it.marcadoEn }

    override suspend fun hayConexion(): Boolean = conexionDisponible
}
