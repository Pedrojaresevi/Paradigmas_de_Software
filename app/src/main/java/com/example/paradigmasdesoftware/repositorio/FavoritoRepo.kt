package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.TipoElemento

/**
 * Contrato de persistencia de favoritos (patrón Repository).
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación.
 *
 * Gestiona el estado de favorito de cualquier elemento (lugar, vehículo o
 * ruta) mediante su tipo y su identificador. El estado de sesión se consulta
 * en [AutenticacionRepo], que es el que lo gestiona.
 */
interface FavoritoRepo {
    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean

    /** Consulta: si el elemento está marcado como favorito. */
    suspend fun esFavorito(tipo: TipoElemento, id: String): Boolean

    /** Quita la marca de favorito del elemento. */
    suspend fun desmarcarFavorito(tipo: TipoElemento, id: String): Boolean
}
