package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseMapaRepo
import com.example.paradigmasdesoftware.repositorio.GeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.MapaRepo

/**
 * SUT (System Under Test) de las HU06 (alta por coordenadas) y HU07 (alta por
 * topónimo). Contiene la lógica de negocio (validación de coordenadas,
 * geocodificación y control de sesión); el repositorio solo persiste.
 *
 * Comprueba el estado REAL de la sesión y del registro a través de
 * [AutenticacionRepo], nunca a través de booleanos del cliente.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class LugarInteresServicio(
    private val lugarInteresRepo: LugarInteresRepo,
    private val autenticacionRepo: AutenticacionRepo,
    private val geocodificadorRepo: GeocodificadorRepo = FirebaseGeocodificadorRepo(),
    private val mapaRepo: MapaRepo = FirebaseMapaRepo(),
    private val favoritoRepo: FavoritoRepo = FirebaseFavoritoRepo()
) {
    suspend fun darAltaPorCoordenadas(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double
    ): LugarInteres {
        // TODO ATDD (HU06):
        //   HU06-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU06-E04 -> NotAccountOwnerException (si
        //               autenticacionRepo.obtenerUsuarioActual()?.email != emailUsuario:
        //               nadie puede dar de alta un lugar A NOMBRE DE OTRA PERSONA;
        //               el correo que llega en el alta debe ser el de la sesión)
        //   HU06-E02 -> InvalidCoordinatesException (si latitud !in -90.0..90.0 || longitud !in -180.0..180.0)
        //   HU06-E01 -> crear LugarInteres, guardarlo en lugarInteresRepo y devolverlo
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun darAltaPorToponimo(
        emailUsuario: String,
        toponimo: String
    ): LugarInteres {
        // TODO ATDD (HU07):
        //   HU07-E04 -> UserNotFoundException (si !autenticacionRepo.hayUsuarioRegistrado(emailUsuario))
        //   HU07-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   Además (tras HU07-E04 y HU07-E03, que van primero) ->
        //   NotAccountOwnerException si autenticacionRepo.obtenerUsuarioActual()?.email
        //   != emailUsuario: nadie puede dar de alta un lugar A NOMBRE DE OTRA PERSONA
        //   HU07-E02 -> ToponymNotFoundException (si geocodificadorRepo.geocodificar(toponimo) == null)
        //   HU07-E01 -> geocodificar, crear LugarInteres, guardarlo en lugarInteresRepo y devolverlo
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarLugares(): List<LugarInteres> {
        // TODO ATDD (HU08):
        //   HU08-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU08-E03 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU08-E01/E02 -> devolver SOLO los lugares del usuario de
        //                   autenticacionRepo.obtenerUsuarioActual() (los de
        //                   otra persona no se muestran nunca), colocando
        //                   primero sus favoritos y, entre ellos, el más
        //                   reciente (HU26)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU09):
        //   El servicio comprueba internamente sesión, conexión y PROPIEDAD
        //   HU09-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU09-E02 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU09-E04 -> NotAccountOwnerException (si lugar.emailUsuario !=
        //               el email de autenticacionRepo.obtenerUsuarioActual():
        //               nadie puede borrar un lugar de OTRA PERSONA)
        //   HU09-E01 -> devolver lugarInteresRepo.eliminarLugar(lugar)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU10):
        //   El servicio valida internamente sesión, coordenadas, conexión y
        //   PROPIEDAD
        //   HU10-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU10-E03 -> InvalidCoordinatesException (si latitud !in -90.0..90.0 || longitud !in -180.0..180.0)
        //   HU10-E02 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU10-E05 -> NotAccountOwnerException (si lugar.emailUsuario !=
        //               el email de autenticacionRepo.obtenerUsuarioActual():
        //               nadie puede modificar un lugar de OTRA PERSONA)
        //   HU10-E01 -> devolver lugarInteresRepo.modificarLugar(lugar)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun darAltaPorClicMapa(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double
    ): LugarInteres {
        // TODO ATDD (HU11):
        //   El servicio valida internamente conexión, coordenadas y datos
        //   (la sesión NO se valida como escenario: la HU11 no tiene E de
        //   sesión; el GIVEN del caso válido sí la activa porque el PDF dice
        //   "está autenticado")
        //   Además -> NotAccountOwnerException SI HAY sesión
        //   (obtenerUsuarioActual() != null) y su email != emailUsuario:
        //   nadie da de alta un lugar A NOMBRE DE OTRA PERSONA (HU11-E01
        //   Then: "asociado al usuario ...")
        //   HU11-E04 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU11-E03 -> InvalidCoordinatesException (si latitud !in -90.0..90.0 || longitud !in -180.0..180.0)
        //   HU11-E02 -> InvalidPlaceDataException (si nombre está vacío)
        //   HU11-E01 -> crear LugarInteres desde el clic, guardarlo y devolverlo
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarMarcadoresMapa(): List<LugarInteres> {
        // TODO ATDD (HU12):
        //   El servicio comprueba internamente sesión, conexión y servicio de mapas
        //   HU12-E05 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU12-E04 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU12-E03 -> MapServiceUnavailableException (si !mapaRepo.hayDisponible())
        //   HU12-E01/E02 -> devolver solo los marcadores del usuario actual
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
