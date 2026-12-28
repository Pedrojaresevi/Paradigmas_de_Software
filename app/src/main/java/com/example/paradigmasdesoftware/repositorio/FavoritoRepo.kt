package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.Favorito

/**
 * Contrato con la persistencia de los elementos marcados como favoritos
 * (HU26: lugares de interés, vehículos y rutas). Permite intercambiar la
 * implementación real (Firebase) por un doble en memoria en las pruebas de
 * aceptación (patrón Repository).
 *
 * Todas las operaciones llevan el email del usuario: los favoritos son
 * PRIVADOS de cada cuenta y nadie puede marcar, consultar ni filtrar los de
 * otra persona (HU30).
 *
 * Solo persiste: la validación de sesión, de conexión y de existencia del
 * elemento es responsabilidad del servicio (SUT).
 */
interface FavoritoRepo {
    /** Marca como favorito el elemento indicado y devuelve si el guardado fue exitoso (HU26). */
    suspend fun marcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean

    /** Desmarca como favorito el elemento indicado (HU29). */
    suspend fun desmarcarFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean

    /** Consulta: ¿el elemento tiene la marca de favorito? (HU29-E03). */
    suspend fun esFavorito(emailUsuario: String, tipo: String, idElemento: String): Boolean

    /**
     * Consulta: favoritos del usuario del tipo indicado, del más reciente al
     * más antiguo, para colocarlos al inicio de los listados (HU26).
     */
    suspend fun listarFavoritos(emailUsuario: String): List<Favorito>

    /** Consulta: estado real de la conexión con la BBDD (HU26-E02). */
    suspend fun hayConexion(): Boolean
}
