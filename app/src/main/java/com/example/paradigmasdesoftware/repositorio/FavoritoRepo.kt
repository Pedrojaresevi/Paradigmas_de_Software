package com.example.paradigmasdesoftware.repositorio

/**
 * Contrato con la persistencia de los elementos marcados como favoritos
 * (HU26: lugares de interés, vehículos y rutas). Permite intercambiar la
 * implementación real (Firebase) por un doble en memoria en las pruebas de
 * aceptación (patrón Repository).
 *
 * Solo persiste: la validación de sesión y de conexión es responsabilidad
 * del servicio (SUT).
 */
interface FavoritoRepo {
    /** Marca como favorito el elemento indicado y devuelve si el guardado fue exitoso (HU26). */
    suspend fun marcarFavorito(tipo: String, idElemento: String): Boolean

    /** Desmarca como favorito el elemento indicado (HU29). */
    suspend fun desmarcarFavorito(tipo: String, idElemento: String): Boolean

    /** Consulta: ¿el elemento tiene la marca de favorito? (HU29-E03). */
    suspend fun esFavorito(tipo: String, idElemento: String): Boolean

    /** Consulta: estado real de la conexión con la BBDD (HU26-E02). */
    suspend fun hayConexion(): Boolean
}
