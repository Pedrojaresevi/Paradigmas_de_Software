package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.MapServiceUnavailableException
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU12 (mostrar marcados en el mapa los lugares de
 * interés dados de alta). Usan dobles en memoria (InMemoryLugarInteresRepo,
 * InMemoryMapaRepo e InMemoryAutRepo): se ejecutan de forma aislada de Firebase
 * y del proveedor de cartografía (patrón Repository). El GIVEN prepara el estado
 * real (sesión, conexión, lugares y disponibilidad del mapa) y el THEN verifica
 * los marcadores devueltos o que un error notifica sin datos.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class VerMarcadoresMapaAT {

    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoMapa: InMemoryMapaRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioLugar: LugarInteresServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y del mapa
        repoLugar = InMemoryLugarInteresRepo()
        repoMapa = InMemoryMapaRepo()
        repoAuth = InMemoryAutRepo()
        servicioLugar = LugarInteresServicio(
            repoLugar,
            repoAuth,
            geocodificadorRepo = InMemoryGeocodificadorRepo(),
            mapaRepo = repoMapa,
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun lugar(nombre: String, latitud: Double, longitud: Double) = LugarInteres(
        nombre = nombre,
        latitud = latitud,
        longitud = longitud,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU12-E01 (Válido: marcadores mostrados) ----------
    @Test
    fun HU12_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión, lugares dados de alta y el
            // servicio de mapas disponible
            repoAuth.sesionActiva = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana", 39.8667, -0.0833)
            repoLugar.lugares[claveLugar("ana@uji.es", "Castillo de Sagunto")] = lugar("Castillo de Sagunto", 39.6783, -0.2767)
            repoMapa.servicioDisponible = true

            // WHEN: se solicitan los marcadores del mapa
            val marcadores = servicioLugar.listarMarcadoresMapa()

            // THEN: se renderizan todos los lugares del usuario
            assertEquals(2, marcadores.size)
            val nombres = marcadores.map { it.nombre }
            assertTrue(nombres.contains("Playa de Burriana"))
            assertTrue(nombres.contains("Castillo de Sagunto"))
        }
    }

    // ---------- HU12-E02 (Válido: sin lugares registrados) ----------
    @Test
    fun HU12_E02() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y mapa disponible pero el
            // usuario no posee ningún lugar de interés registrado
            repoAuth.sesionActiva = true
            repoMapa.servicioDisponible = true

            // WHEN: se solicitan los marcadores del mapa
            val marcadores = servicioLugar.listarMarcadoresMapa()

            // THEN: el mapa carga sin marcadores y sin errores
            assertNotNull(marcadores)
            assertTrue(marcadores.isEmpty())
        }
    }

    // ---------- HU12-E03 (Inválido: servicio de mapas no disponible) ----------
    @Test
    fun HU12_E03() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y lugares guardados pero el
            // proveedor de cartografía NO responde
            repoAuth.sesionActiva = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana", 39.8667, -0.0833)
            repoMapa.servicioDisponible = false

            // WHEN: se solicitan los marcadores del mapa
            // THEN: se notifica el fallo del servicio → MapServiceUnavailableException
            assertThrows(MapServiceUnavailableException::class.java) {
                runBlocking { servicioLugar.listarMarcadoresMapa() }
            }
            // THEN: los lugares del usuario siguen intactos en la BBDD
            assertEquals(1, repoLugar.lugares.size)
        }
    }

    // ---------- HU12-E04 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU12_E04() {
        runBlocking {
            // GIVEN: hay sesión activa pero se produce una caída de conexión
            // con la BBDD al leer las ubicaciones
            repoAuth.sesionActiva = true
            repoLugar.conexionDisponible = false

            // WHEN: se solicitan los marcadores del mapa
            // THEN: no se pueden recuperar los lugares → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioLugar.listarMarcadoresMapa() }
            }
        }
    }

    // ---------- HU12-E05 (Inválido: sin sesión activa) ----------
    @Test
    fun HU12_E05() {
        runBlocking {
            // GIVEN: NO hay sesión activa (privacidad de los lugares personales)
            repoAuth.sesionActiva = false
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana", 39.8667, -0.0833)

            // WHEN: se solicitan los marcadores del mapa
            // THEN: se restringe la visualización → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioLugar.listarMarcadoresMapa() }
            }
        }
    }
}
