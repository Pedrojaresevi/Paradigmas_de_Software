package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseRutaRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseVehiculoRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.RutaRepo
import com.example.paradigmasdesoftware.repositorio.VehiculoRepo

/**
 * SUT (System Under Test) de la HU26: marcar como favorito cada elemento de
 * la aplicación (lugares de interés, vehículos y rutas) para que aparezcan
 * los primeros cuando se listan.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * Recibe además los repositorios donde viven los elementos marcados, para
 * poder comprobar que existen antes de guardar la marca: no tiene sentido
 * marcar favorito algo que ya no está en la base de datos.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class FavoritoServicio(
    private val favoritoRepo: FavoritoRepo,
    private val autenticacionRepo: AutenticacionRepo = FirebaseAutRepo(),
    private val lugarInteresRepo: LugarInteresRepo = FirebaseLugarInteresRepo(),
    private val vehiculoRepo: VehiculoRepo = FirebaseVehiculoRepo(),
    private val rutaRepo: RutaRepo = FirebaseRutaRepo()
) {
    suspend fun marcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU26):
        //   El servicio valida internamente sesión y conexión
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU26)
        //   Orden: sesión -> conexión -> existencia -> guardado
        //   HU26-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU26-E02 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   E04 -> PlaceNotFoundException / VehicleNotFoundException /
        //          RouteNotAvailableException si el elemento no existe
        //   E05 -> la existencia se comprueba sobre LOS DATOS VISIBLES DEL
        //          USUARIO ACTUAL: un lugar, vehículo o ruta de OTRA persona
        //          cuenta como inexistente y lanza la MISMA excepción (nadie
        //          puede marcar favorito algo que no es suyo)
        //   HU26-E01 -> devolver favoritoRepo.marcarFavorito(emailUsuario, tipo, idElemento)
        //               con el emailUsuario de autenticacionRepo.obtenerUsuarioActual()
        //               y los tipos soportados "lugar", "vehiculo" y "ruta"
        //   Los favoritos se posicionan al inicio de los listados
        //   (LugarInteresServicio, VehiculoServicio y RutaServicio), del más
        //   reciente al más antiguo
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun desmarcarFavorito(tipo: String, idElemento: String): Boolean {
        // TODO ATDD (HU29):
        //   El servicio valida internamente sesión, conexión y la marca actual
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU29)
        //   Orden: sesión -> conexión -> existencia -> marca
        //   HU29-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU29-E02 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   E05 -> la existencia se comprueba sobre LOS DATOS VISIBLES DEL
        //          USUARIO ACTUAL: lo de otra persona cuenta como
        //          inexistente (PlaceNotFoundException / VehicleNotFoundException /
        //          RouteNotAvailableException), igual que en HU26
        //   HU29-E03 -> NotFavoriteException (si !favoritoRepo.esFavorito(emailUsuario, tipo, idElemento))
        //   HU29-E01 -> devolver favoritoRepo.desmarcarFavorito(emailUsuario, tipo, idElemento)
        //   El elemento sale del inicio del listado
        throw NotImplementedError("SUT sin implementar todavía")
    }

    /**
     * Filtra la lista indicada dejando solo los favoritos del usuario.
     *
     * @param orden "reciente" (por defecto: lo último marcado primero),
     *              "alfabetico" o "original" (el orden de la lista recibida).
     */
    suspend fun filtrarFavoritos(
        tipo: String,
        idsElementos: List<String>,
        orden: String = "reciente"
    ): List<String> {
        // TODO ATDD (HU30):
        //   El servicio valida internamente la conexión con la BBDD
        //   (la sesión NO se valida: no aparece en los escenarios de la HU30)
        //   HU30-E03 -> NoConnectionException (si !favoritoRepo.hayConexion())
        //   HU30-E01 -> devolver los idsElementos marcados como favorito del
        //               tipo indicado POR EL USUARIO ACTUAL (sin mezclar
        //               tipos), ordenados según [orden]:
        //                 "reciente"  -> del más reciente al más antiguo (defecto)
        //                 "alfabetico"-> de la A a la Z
        //                 "original"  -> como venían en la lista recibida
        //   HU30-E02 -> devolver lista vacía si ningún elemento es favorito
        //               (sin excepción: búsqueda vacía válida)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
