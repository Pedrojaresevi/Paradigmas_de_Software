package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.claveLugar
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryMapaRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU08 (consulta de la lista de lugares de
 * interés). Usan dobles en memoria (InMemoryLugarInteresRepo e
 * InMemoryAutRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (sesión, conexión, lugares) y
 * el THEN verifica la lista devuelta o que un error no altera el estado.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ListarLugaresAT {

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

    private fun lugarDePrueba(nombre: String) = LugarInteres(
        nombre = nombre,
        latitud = 39.4699,
        longitud = -0.3763,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU08-E01 (Válido: consulta con lugares guardados) ----------
    @Test
    fun HU08_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y lugares guardados en la BBDD
            repoAuth.sesionActiva = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Valencia")] = lugarDePrueba("Valencia")
            repoLugar.lugares[claveLugar("ana@uji.es", "Burriana")] = lugarDePrueba("Burriana")
            // ...y un lugar que es de OTRA persona: no es suyo, no lo verá
            repoLugar.lugares[claveLugar("otra_persona@uji.es", "Madrid")] = LugarInteres(
                nombre = "Madrid",
                latitud = 40.4168,
                longitud = -3.7038,
                emailUsuario = "otra_persona@uji.es"
            )

            // WHEN: se solicita la lista de lugares
            val lista = servicioLugar.listarLugares()

            // THEN: se devuelven solo sus lugares guardados
            assertEquals(2, lista.size)
            assertTrue(lista.any { it.nombre == "Valencia" })
            assertTrue(lista.any { it.nombre == "Burriana" })
            // THEN: el lugar de otra persona no aparece en su lista
            assertFalse(lista.any { it.nombre == "Madrid" })
        }
    }

    // ---------- HU08-E02 (Válido: consulta sin lugares guardados) ----------
    @Test
    fun HU08_E02() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión pero la BBDD está vacía
            repoAuth.sesionActiva = true
            repoLugar.lugares.clear()

            // WHEN: se solicita la lista de lugares
            val lista = servicioLugar.listarLugares()

            // THEN: se devuelve una lista vacía (sin fallos)
            assertTrue(lista.isEmpty())
        }
    }

    // ---------- HU08-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU08_E03() {
        // GIVEN: hay sesión activa pero NO hay conexión a la BBDD
        repoAuth.sesionActiva = true
        repoLugar.conexionDisponible = false

        // WHEN: se solicita la lista de lugares
        // THEN: la consulta NO se realiza → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioLugar.listarLugares() }
        }
        // THEN: el repositorio no se altera
        assertTrue(repoLugar.lugares.isEmpty())
    }

    // ---------- HU08-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU08_E04() {
        // GIVEN: NO hay sesión activa (el usuario no ha iniciado sesión)
        repoAuth.sesionActiva = false

        // WHEN: se solicita la lista de lugares
        // THEN: la consulta NO se realiza → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioLugar.listarLugares() }
        }
        // THEN: el repositorio no se altera
        assertTrue(repoLugar.lugares.isEmpty())
    }
}
