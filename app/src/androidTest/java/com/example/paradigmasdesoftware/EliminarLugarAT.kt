package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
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
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU09 (eliminación de un lugar de interés).
 * Usan dobles en memoria (InMemoryLugarInteresRepo e InMemoryAutRepo): se
 * ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN prepara
 * el estado real (sesión, conexión, lugares) y el THEN verifica que un error
 * no altera el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EliminarLugarAT {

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

    private fun lugarDePrueba() = LugarInteres(
        nombre = "Valencia",
        latitud = 39.4699,
        longitud = -0.3763,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU09-E01 (Válido: eliminación exitosa) ----------
    @Test
    fun HU09_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y el lugar está dado de alta
            repoAuth.sesionActiva = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Valencia")] = lugarDePrueba()

            // WHEN: se solicita eliminar el lugar
            val resultado = servicioLugar.eliminarLugar(lugarDePrueba())

            // THEN: el lugar se elimina correctamente y ya no está almacenado
            assertTrue(resultado)
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }

    // ---------- HU09-E02 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU09_E02() {
        // GIVEN: hay sesión activa pero NO hay conexión a la BBDD
        repoAuth.sesionActiva = true
        repoLugar.conexionDisponible = false
        repoLugar.lugares[claveLugar("ana@uji.es", "Valencia")] = lugarDePrueba()

        // WHEN: se solicita eliminar el lugar
        // THEN: el lugar NO se elimina → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioLugar.eliminarLugar(lugarDePrueba()) }
        }
        // THEN: el lugar sigue almacenado (el estado no se altera)
        assertTrue(repoLugar.lugares.containsKey(claveLugar("ana@uji.es", "Valencia")))
    }

    // ---------- HU09-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU09_E03() {
        // GIVEN: NO hay sesión activa, pero el lugar está dado de alta
        repoAuth.sesionActiva = false
        repoLugar.lugares[claveLugar("ana@uji.es", "Valencia")] = lugarDePrueba()

        // WHEN: se solicita eliminar el lugar
        // THEN: el lugar NO se elimina → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioLugar.eliminarLugar(lugarDePrueba()) }
        }
        // THEN: el lugar sigue almacenado (el estado no se altera)
        assertTrue(repoLugar.lugares.containsKey(claveLugar("ana@uji.es", "Valencia")))
    }

    // ---------- HU09-E04 (Inválido: el lugar es de otra persona) ----------
    @Test
    fun HU09_E04() {
        // GIVEN: hay sesión activa (ana@uji.es) y conexión, y el lugar
        // existe en la BBDD PERO ES DE OTRA PERSONA (pedro@uji.es)
        repoAuth.sesionActiva = true
        val lugarAjeno = LugarInteres(
            nombre = "Jardín de Pedro",
            latitud = 39.4699,
            longitud = -0.3763,
            emailUsuario = "pedro@uji.es"
        )
        repoLugar.lugares[claveLugar("pedro@uji.es", "Jardín de Pedro")] = lugarAjeno

        // WHEN: ana intenta eliminar el lugar de pedro
        // THEN: el lugar NO se elimina → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioLugar.eliminarLugar(lugarAjeno) }
        }
        // THEN: el lugar de pedro sigue almacenado (el estado no se altera)
        assertTrue(
            repoLugar.lugares.containsKey(claveLugar("pedro@uji.es", "Jardín de Pedro"))
        )
    }
}
