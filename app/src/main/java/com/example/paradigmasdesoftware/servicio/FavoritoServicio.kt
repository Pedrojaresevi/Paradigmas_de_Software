package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.TipoElemento
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo

/**
 * SUT (System Under Test) de la HU31: desmarcar un elemento como favorito.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * Recibe los repositorios de los que depende (patrón Repository): comprueba el
 * estado REAL de la sesión a través de [AutenticacionRepo] y la conexión a la
 * BBDD a través de [FavoritoRepo] — nunca a través de booleanos del cliente.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class FavoritoServicio(
    private val favoritoRepo: FavoritoRepo,
    private val autenticacionRepo: AutenticacionRepo
) {
    suspend fun desmarcarFavorito(tipo: TipoElemento, id: String): Boolean {
        // TODO ATDD (HU31):
        //   El servicio comprueba internamente sesión, conexión y estado del favorito
        //   HU31-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU31-E02 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   HU31-E03 -> NotFavoriteException (si !favoritoRepo.esFavorito(tipo, id))
        //   HU31-E01 -> favoritoRepo.desmarcarFavorito(tipo, id) y devolver true
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
