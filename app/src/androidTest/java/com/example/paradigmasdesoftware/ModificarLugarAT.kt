package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryMapaRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU10 (modificación de un lugar de interés).
 * Usan dobles en memoria (InMemoryLugarInteresRepo e InMemoryAutRepo): se
 * ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN prepara
 * el estado real (sesión, conexión, lugar original) y el THEN verifica que un
 * error no sobreescribe los datos originales.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ModificarLugarAT {

    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioLugar: LugarInteresServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoLugar = InMemoryLugarInteresRepo()
        repoAuth = InMemoryAutRepo()
        servicioLugar = LugarInteresServicio(
            repoLugar,
            repoAuth,
            geocodificadorRepo = InMemoryGeocodificadorRepo(),
            mapaRepo = InMemoryMapaRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun lugarOriginal() = LugarInteres(
        nombre = "Valencia",
        latitud = 39.4699,
        longitud = -0.3763,
        emailUsuario = "ana@uji.es"
    )

    private fun lugarModificado() = LugarInteres(
        nombre = "Valencia",
        latitud = 40.4168,
        longitud = -3.7038,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU10-E01 (Válido: modificación exitosa) ----------
    @Test
    fun HU10_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y el lugar está dado de alta
            // con sus datos originales
            repoAuth.sesionActiva = true
            repoLugar.lugares["Valencia"] = lugarOriginal()

            // WHEN: se solicita modificar el lugar con datos válidos
            val resultado = servicioLugar.modificarLugar(lugarModificado())

            // THEN: la modificación se persiste correctamente
            assertTrue(resultado)
            val guardado = repoLugar.lugares.getValue("Valencia")
            assertEquals(40.4168, guardado.latitud, 0.0001)
            assertEquals(-3.7038, guardado.longitud, 0.0001)
        }
    }

    // ---------- HU10-E02 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU10_E02() {
        // GIVEN: hay sesión activa pero NO hay conexión a la BBDD
        repoAuth.sesionActiva = true
        repoLugar.conexionDisponible = false
        repoLugar.lugares["Valencia"] = lugarOriginal()

        // WHEN: se solicita modificar el lugar
        // THEN: la modificación NO se realiza → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioLugar.modificarLugar(lugarModificado()) }
        }
        // THEN: los datos originales se mantienen sin desincronizar
        val guardado = repoLugar.lugares.getValue("Valencia")
        assertEquals(39.4699, guardado.latitud, 0.0001)
        assertEquals(-0.3763, guardado.longitud, 0.0001)
    }

    // ---------- HU10-E03 (Inválido: nueva ubicación no válida) ----------
    @Test
    fun HU10_E03() {
        // GIVEN: hay sesión activa y conexión pero el lugar está dado de alta
        repoAuth.sesionActiva = true
        repoLugar.lugares["Valencia"] = lugarOriginal()

        // WHEN: se solicita modificar el lugar con coordenadas fuera de límites
        // THEN: la modificación NO se realiza → InvalidCoordinatesException
        val ubicacionInvalida = lugarModificado().copy(latitud = 120.0)
        assertThrows(InvalidCoordinatesException::class.java) {
            runBlocking { servicioLugar.modificarLugar(ubicacionInvalida) }
        }
        // THEN: los datos originales no se sobreescriben
        val guardado = repoLugar.lugares.getValue("Valencia")
        assertEquals(39.4699, guardado.latitud, 0.0001)
        assertEquals(-0.3763, guardado.longitud, 0.0001)
    }

    // ---------- HU10-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU10_E04() {
        // GIVEN: NO hay sesión activa, pero el lugar está dado de alta
        repoAuth.sesionActiva = false
        repoLugar.lugares["Valencia"] = lugarOriginal()

        // WHEN: se solicita modificar el lugar
        // THEN: la modificación NO se realiza → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioLugar.modificarLugar(lugarModificado()) }
        }
        // THEN: los datos originales no se sobreescriben
        val guardado = repoLugar.lugares.getValue("Valencia")
        assertEquals(39.4699, guardado.latitud, 0.0001)
        assertEquals(-0.3763, guardado.longitud, 0.0001)
    }
}
