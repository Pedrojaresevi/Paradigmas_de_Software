package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.ToponymNotFoundException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.GeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.MapboxGeocodificadorRepo

/**
 * SUT (System Under Test) de las HU06 (alta por coordenadas) y HU07 (alta por
 * topónimo). Contiene la lógica de negocio (validación de coordenadas,
 * geocodificación y control de sesión); el repositorio solo persiste.
 *
 * Comprueba el estado REAL de la sesión y del registro a través de
 * [AutenticacionRepo], nunca a través de booleanos del cliente.
 *
 * ATDD: las HU06 (coordenadas) y HU07 (topónimo) están implementadas;
 * la HU08-HU10 siguen sin lógica (NotImplementedError) para que sus
 * pruebas de aceptación fallen.
 */
class LugarInteresServicio(
    private val lugarInteresRepo: LugarInteresRepo,
    private val autenticacionRepo: AutenticacionRepo,
    val geocodificadorRepo: GeocodificadorRepo = MapboxGeocodificadorRepo()
) {
    /**
     * Da de alta un lugar de interés a partir de sus coordenadas (HU06).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la sesión activa y después la validez de las coordenadas, de
     * modo que un error no deja ningún estado alterado en el repositorio.
     *
     * Patrones: Facade (la fachada de dominio que usa la UI), Repository
     * (la persistencia va contra [LugarInteresRepo]) y Proxy (la comprobación
     * de sesión actúa como intermediario antes de delegar).
     *
     * @param emailUsuario propietario del lugar (aislamiento por usuario).
     * @param nombre nombre visible del lugar de interés.
     * @param latitud grados decimales entre -90 y 90.
     * @param longitud grados decimales entre -180 y 180.
     * @return el lugar de interés dado de alta.
     * @throws SessionNotActiveException si no hay sesión activa (HU06-E03).
     * @throws InvalidCoordinatesException si las coordenadas están fuera de
     *         rango (HU06-E02).
     */
    suspend fun darAltaPorCoordenadas(
        emailUsuario: String,
        nombre: String,
        latitud: Double,
        longitud: Double,
        descripcion: String = ""
    ): LugarInteres {
        // HU06-E03: la sesión se consulta en el repo real, nunca en un booleano del cliente
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU06-E02: validación de coordenadas geográficas antes de persistir
        if (latitud !in -90.0..90.0 || longitud !in -180.0..180.0) {
            throw InvalidCoordinatesException()
        }

        // HU06-E01: se persiste el lugar y se devuelve la confirmación del alta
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
     * Da de alta un lugar de interés a partir de su topónimo (HU07).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero que el usuario esté registrado (E04), después la sesión activa
     * (E03) y por último la geocodificación (E02); ningún fallo deja estado
     * alterado en el repositorio.
     *
     * Patrones: Facade (fachada de dominio), Repository (la persistencia va
     * contra [LugarInteresRepo] y la búsqueda contra [GeocodificadorRepo]) y
     * Proxy (registro y sesión actúan como intermediarios antes de delegar).
     *
     * @param emailUsuario propietario del lugar (aislamiento por usuario).
     * @param toponimo texto libre a geocodificar (ej. "Valencia").
     * @return el lugar de interés dado de alta con las coordenadas resueltas.
     * @throws UserNotFoundException si el usuario no está registrado (HU07-E04).
     * @throws SessionNotActiveException si no hay sesión activa (HU07-E03).
     * @throws ToponymNotFoundException si el topónimo no corresponde a ninguna
     *         ubicación real (HU07-E02).
     */
    suspend fun darAltaPorToponimo(
        emailUsuario: String,
        toponimo: String,
        coordenadasResueltas: Coordenadas? = null,
        descripcion: String = ""
    ): LugarInteres {
        // HU07-E04: funciones de búsqueda y guardado solo para cuentas registradas
        if (!autenticacionRepo.hayUsuarioRegistrado(emailUsuario)) {
            throw UserNotFoundException()
        }

        // HU07-E03: denegar el alta sin sesión autenticada
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU07-E02: si la alternativa ya fue geocodificada y seleccionada en UI,
        // respetamos exactamente sus coordenadas para evitar re-geocodificaciones
        // ambiguas; si no, resolvemos el topónimo contra el geocodificador.
        val coordenadas = coordenadasResueltas
            ?: geocodificadorRepo.geocodificar(toponimo)
            ?: throw ToponymNotFoundException()

        // HU07-E01: se persiste y se devuelve el alta
        val lugar = LugarInteres(
            nombre = toponimo,
            latitud = coordenadas.latitud,
            longitud = coordenadas.longitud,
            emailUsuario = emailUsuario,
            descripcion = descripcion
        )
        lugarInteresRepo.darAltaLugar(lugar)
        return lugar
    }

    /**
     * Devuelve la lista de lugares de interés del usuario (HU08).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la sesión activa (E04) y después la conexión a la BBDD (E03);
     * ningún fallo deja estado alterado en el repositorio.
     *
     * Patrones: Facade (fachada de dominio), Repository (la consulta va
     * contra [LugarInteresRepo]) y Proxy (sesión y conexión actúan como
     * intermediarios antes de delegar).
     *
     * @return lista de lugares de interés (puede ser vacía HU08-E02).
     * @throws SessionNotActiveException si no hay sesión activa (HU08-E04).
     * @throws NoConnectionException si no hay conexión a la BBDD (HU08-E03).
     */
    suspend fun listarLugares(): List<LugarInteres> {
        // HU08-E04: consulta solo para usuarios autenticados
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU08-E03: sin conexión no se puede consultar la BBDD
        if (!lugarInteresRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU08-E01/E02: se devuelve la lista (con datos o vacía)
        return lugarInteresRepo.listarLugares()
    }

    /**
     * Elimina un lugar de interés (HU09).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la sesión activa (E03) y después la conexión a la BBDD (E02);
     * ningún fallo deja estado alterado en el repositorio.
     *
     * Patrones: Facade (fachada de dominio), Repository (la persistencia va
     * contra [LugarInteresRepo]) y Proxy (sesión y conexión actúan como
     * intermediarios antes de delegar).
     *
     * @param lugar lugar a eliminar (se usa su nombre como clave).
     * @return true si se eliminó, false si no existía.
     * @throws SessionNotActiveException si no hay sesión activa (HU09-E03).
     * @throws NoConnectionException si no hay conexión a la BBDD (HU09-E02).
     */
    suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        // HU09-E03: eliminación solo para usuarios autenticados
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU09-E02: sin conexión no se puede modificar la BBDD
        if (!lugarInteresRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU09-E01: se elimina el lugar del repositorio
        return lugarInteresRepo.eliminarLugar(lugar)
    }

    /**
     * Modifica un lugar de interés existente (HU10).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la sesión activa (E04), después la validez de las coordenadas
     * (E03) y por último la conexión (E02); ningún fallo deja estado
     * alterado en el repositorio (los datos originales se conservan).
     *
     * Patrones: Facade (fachada de dominio), Repository (la persistencia va
     * contra [LugarInteresRepo]) y Proxy (sesión, validación y conexión
     * actúan como intermediarios antes de delegar).
     *
     * @param lugar lugar con los nuevos datos (nombre debe coincidir con el
     *        lugar original para identificarlo).
     * @return true si se modificó, false si no existía.
     * @throws SessionNotActiveException si no hay sesión activa (HU10-E04).
     * @throws InvalidCoordinatesException si las coordenadas están fuera de
     *         rango (HU10-E03).
     * @throws NoConnectionException si no hay conexión a la BBDD (HU10-E02).
     */
    suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        // HU10-E04: modificación solo para usuarios autenticados
        if (!autenticacionRepo.haySesionActiva()) {
            throw SessionNotActiveException()
        }

        // HU10-E03: validación de coordenadas geográficas antes de persistir
        if (lugar.latitud !in -90.0..90.0 || lugar.longitud !in -180.0..180.0) {
            throw InvalidCoordinatesException()
        }

        // HU10-E02: sin conexión no se puede modificar la BBDD
        if (!lugarInteresRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU10-E01: se modifica el lugar en el repositorio
        return lugarInteresRepo.modificarLugar(lugar)
    }
}
