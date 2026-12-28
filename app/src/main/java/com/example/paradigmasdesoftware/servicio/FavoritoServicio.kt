package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo

/**
 * SUT (System Under Test) de la HU26: marcar como favorito cada elemento de
 * la aplicación (lugares de interés, vehículos y rutas) para que aparezcan
 * los primeros cuando se listan.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class FavoritoServicio(
    private val favoritoRepo: FavoritoRepo,
    private val autenticacionRepo: AutenticacionRepo = FirebaseAutRepo()
) {
    suspend fun marcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU26):
        //   El servicio valida internamente sesión y conexión
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU26)
        //   Orden: sesión -> conexión -> guardado
        //   HU26-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU26-E02 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   HU26-E01 -> devolver favoritoRepo.marcarFavorito(emailUsuario, tipo, idElemento)
        //               con el emailUsuario de autenticacionRepo.obtenerUsuarioActual()
        //               y los tipos soportados "lugar", "vehiculo" y "ruta"
        //   Fase verde: además se validará que el elemento existe en la BBDD
        //   (PlaceNotFoundException / VehicleNotFoundException / etc.) y los
        //   favoritos se posicionan al inicio de los listados
        //   (LugarInteresServicio, VehiculoServicio y RutaServicio)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun desmarcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29):
        //   El servicio valida internamente sesión, conexión y la marca actual
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU29)
        //   Orden: sesión -> conexión -> marca
        //   HU29-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU29-E02 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   HU29-E03 -> NotFavoriteException (si !favoritoRepo.esFavorito(emailUsuario, tipo, idElemento))
        //   HU29-E01 -> devolver favoritoRepo.desmarcarFavorito(emailUsuario, tipo, idElemento)
        //   Fase verde: el elemento se reordena fuera del inicio del listado
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun filtrarFavoritos(tipo: String, idsElementos: List<String>): List<String> {
        // TODO ATDD (HU30):
        //   El servicio valida internamente la conexión con la BBDD
        //   (la sesión NO se valida: no aparece en los escenarios de la HU30)
        //   HU30-E03 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   HU30-E01 -> devolver los idsElementos que estén marcados como
        //               favorito del tipo indicado por el usuario de
        //               autenticacionRepo.obtenerUsuarioActual() (sin mezclar
        //               tipos); por defecto, los favoritos salen del más
        //               reciente al más antiguo
        //   HU30-E02 -> devolver lista vacía si ningún elemento es favorito
        //               (sin excepción: búsqueda vacía válida)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
