package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.InvalidPlaceDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.repositorio.claveLugar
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
 * Pruebas de aceptación de la HU11 (alta de un lugar de interés clicando
 * sobre el mapa). Usan dobles en memoria (InMemoryLugarInteresRepo e
 * InMemoryAutRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (sesión, conexión, coordenadas
 * del clic y datos del formulario) y el THEN verifica que el lugar se persiste
 * o que un error no registra el punto en el mapa.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class AltaLugarPorClicMapaAT {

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

    // ---------- HU11-E01 (Válido: lugar creado desde el mapa) ----------
    @Test
    fun HU11_E01() {
        runBlocking {
            // GIVEN: hay sesión activa (ana@uji.es), conexión, el clic arroja
            // coordenadas válidas y el formulario tiene datos correctos
            repoAuth.sesionActiva = true
            repoLugar.conexionDisponible = true

            // WHEN: se envía el alta del lugar clicado en el mapa
            val lugar = servicioLugar.darAltaPorClicMapa(
                emailUsuario = "ana@uji.es",
                nombre = "Playa de Burriana",
                latitud = 39.8667,
                longitud = -0.0833
            )

            // THEN: el lugar se crea y persiste en el repositorio
            assertEquals("Playa de Burriana", lugar.nombre)
            assertTrue(repoLugar.lugares.containsKey(claveLugar("ana@uji.es", "Playa de Burriana")))
            assertEquals(39.8667, repoLugar.lugares.getValue(claveLugar("ana@uji.es", "Playa de Burriana")).latitud, 0.0001)
        }
    }

    // ---------- HU11-E02 (Inválido: nombre vacío en el formulario) ----------
    @Test
    fun HU11_E02() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y las coordenadas del clic
            // son válidas pero el usuario no introduce el nombre obligatorio
            repoAuth.sesionActiva = true
            repoLugar.conexionDisponible = true

            // WHEN: se envía el alta sin nombre
            // THEN: el punto NO se registra → InvalidPlaceDataException
            assertThrows(InvalidPlaceDataException::class.java) {
                runBlocking {
                    servicioLugar.darAltaPorClicMapa(
                        emailUsuario = "ana@uji.es",
                        nombre = "",
                        latitud = 39.8667,
                        longitud = -0.0833
                    )
                }
            }
            // THEN: el repositorio queda sin el punto sin datos
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }

    // ---------- HU11-E03 (Inválido: coordenadas no válidas del mapa) ----------
    @Test
    fun HU11_E03() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión, pero la interacción con la
            // API cartográfica devuelve coordenadas fuera de límites
            repoAuth.sesionActiva = true
            repoLugar.conexionDisponible = true

            // WHEN: se envía el alta con coordenadas erróneas
            // THEN: el punto NO se registra → InvalidCoordinatesException
            assertThrows(InvalidCoordinatesException::class.java) {
                runBlocking {
                    servicioLugar.darAltaPorClicMapa(
                        emailUsuario = "ana@uji.es",
                        nombre = "Punto erróneo",
                        latitud = 120.0,
                        longitud = -0.0833
                    )
                }
            }
            // THEN: no se guardan coordenadas geográficas erróneas
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }

    // ---------- HU11-E04 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU11_E04() {
        runBlocking {
            // GIVEN: hay sesión activa pero NO hay comunicación con la base
            // de datos, con coordenadas y datos correctos
            repoAuth.sesionActiva = true
            repoLugar.conexionDisponible = false

            // WHEN: se envía el alta desde el mapa
            // THEN: el punto NO se persiste → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioLugar.darAltaPorClicMapa(
                        emailUsuario = "ana@uji.es",
                        nombre = "Playa de Burriana",
                        latitud = 39.8667,
                        longitud = -0.0833
                    )
                }
            }
            // THEN: el mapa informa de que el lugar no se ha persistido
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }
}
