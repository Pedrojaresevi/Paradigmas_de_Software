package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.InvalidPlaceDataException
import com.example.paradigmasdesoftware.excepciones.MapServiceUnavailableException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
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
    private val mapaRepo: MapaRepo = FirebaseMapaRepo()
) {
    suspend fun darAltaPorCoordenadas(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double
    ): LugarInteres {
        // TODO ATDD (HU06):
        //   HU06-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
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
        //   HU07-E02 -> ToponymNotFoundException (si geocodificadorRepo.geocodificar(toponimo) == null)
        //   HU07-E01 -> geocodificar, crear LugarInteres, guardarlo en lugarInteresRepo y devolverlo
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarLugares(): List<LugarInteres> {
        // TODO ATDD (HU08):
        //   HU08-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU08-E03 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU08-E01/E02 -> devolver lugarInteresRepo.listarLugares() (lista con datos o vacía)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU09):
        //   El servicio comprueba internamente sesión y conexión
        //   HU09-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU09-E02 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU09-E01 -> devolver lugarInteresRepo.eliminarLugar(lugar)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU10):
        //   El servicio valida internamente sesión, coordenadas y conexión
        //   HU10-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU10-E03 -> InvalidCoordinatesException (si latitud !in -90.0..90.0 || longitud !in -180.0..180.0)
        //   HU10-E02 -> NoConnectionException (si !lugarInteresRepo.hayConexion())
        //   HU10-E01 -> devolver lugarInteresRepo.modificarLugar(lugar)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    /**
     * Da de alta un lugar de interés a partir de un clic sobre el mapa (HU11).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la conexión con la base de datos, después la validez de las
     * coordenadas recibidas del mapa y por último el nombre del formulario;
     * ningún fallo deja ningún estado alterado en el repositorio.
     *
     * La sesión NO se valida porque no aparece en los escenarios de la HU11.
     *
     * Patrones: Facade (fachada de dominio que usa la UI) y Repository (la
     * persistencia va contra [LugarInteresRepo]).
     *
     * @param emailUsuario propietario del lugar (aislamiento por usuario).
     * @param nombre nombre visible del lugar introducido en el formulario.
     * @param latitud grados decimales entre -90 y 90.
     * @param longitud grados decimales entre -180 y 180.
     * @param descripcion nota opcional del usuario (campo opcional del formulario).
     * @return el lugar de interés creado desde el clic.
     * @throws NoConnectionException si no hay comunicación con la BBDD (HU11-E04).
     * @throws InvalidCoordinatesException si las coordenadas del clic están
     *         fuera de rango (HU11-E03).
     * @throws InvalidPlaceDataException si el nombre del formulario está vacío (HU11-E02).
     */
    suspend fun darAltaPorClicMapa(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double,
        descripcion: String = ""
    ): LugarInteres {
        // HU11-E04: sin comunicación con la BBDD no se persiste el punto
        if (!lugarInteresRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU11-E03: validar las coordenadas devueltas por el mapa antes de guardar
        if (latitud !in -90.0..90.0 || longitud !in -180.0..180.0) {
            throw InvalidCoordinatesException()
        }

        // HU11-E02: el nombre del formulario es obligatorio
        if (nombre.isBlank()) {
            throw InvalidPlaceDataException()
        }

        // HU11-E01: se crea el lugar desde el clic, se persiste y se devuelve
        val lugar = LugarInteres(
            nombre = nombre,
            latitud = latitud,
            longitud = longitud,
            emailUsuario = emailUsuario,
            descripcion = descripcion
        )
        lugarInteresRepo.darAltaLugar(lugar)
        return lugar
    }

    /**
     * Devuelve los lugares de interés que deben mostrarse como marcadores en
     * el mapa (HU12).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la sesión activa (privacidad de los lugares personales), después
     * la conexión con la base de datos y por último la disponibilidad del
     * proveedor de cartografía; ningún fallo deja estado alterado.
     *
     * Patrones: Facade (fachada de dominio que usa la UI), Repository (los
     * lugares vienen de [LugarInteresRepo] y el estado del mapa de [MapaRepo])
     * y Proxy (sesión y disponibilidad actúan como intermediarios antes de
     * delegar).
     *
     * @return todos los lugares de interés registrados, o una lista vacía si
     *         aún no hay ninguno.
     * @throws SessionNotActiveException si no hay sesión activa (HU12-E05).
     * @throws NoConnectionException si no hay comunicación con la BBDD (HU12-E04).
     * @throws MapServiceUnavailableException si el servicio de mapas no
     *         responde (HU12-E03).
     */
    suspend fun listarMarcadoresMapa(): List<LugarInteres> {
        // HU12-E05: los lugares personales solo se muestran con sesión activa
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU12-E04: sin comunicación con la BBDD no se recuperan los lugares
        if (!lugarInteresRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU12-E03: el proveedor de cartografía debe estar operativo
        if (!mapaRepo.hayDisponible()) {
            throw MapServiceUnavailableException()
        }

        // HU12-E01/E02: se devuelven todos los lugares (con datos o vacía)
        return lugarInteresRepo.listarLugares()
    }
}
