package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidMobilityMethodException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.claveLugar
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryEnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryPrecioCombustibleRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU18a (obtener una ruta en coche entre dos
 * lugares de interés para visualizarla en el mapa). Usan dobles en memoria
 * (InMemoryLugarInteresRepo, InMemoryRutaRepo e InMemoryEnrutamientoRepo): se
 * ejecutan de forma aislada de Firebase y de la API de enrutamiento (patrón
 * Repository). El GIVEN prepara el estado real (conexión, lugares dados de
 * alta, método de movilidad y viabilidad del trayecto) y el THEN verifica la
 * ruta calculada o que un error impide el cálculo.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU18.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ObtenerRutaEnCocheAT {

    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoEnrutamiento: InMemoryEnrutamientoRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y de la API
        repoLugar = InMemoryLugarInteresRepo()
        repoRuta = InMemoryRutaRepo()
        repoEnrutamiento = InMemoryEnrutamientoRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            repoLugar,
            repoEnrutamiento,
            autenticacionRepo = InMemoryAutRepo(),
            precioCombustibleRepo = InMemoryPrecioCombustibleRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun lugar(nombre: String) = LugarInteres(
        nombre = nombre,
        latitud = 39.8667,
        longitud = -0.0833,
        emailUsuario = "ana@uji.es"
    )

    /** Los dos puntos de la ruta están dados de alta en la BBDD. */
    private fun registrarLugares() {
        repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")
        repoLugar.lugares[claveLugar("ana@uji.es", "Castillo de Sagunto")] = lugar("Castillo de Sagunto")
    }

    // ---------- HU18a-E01 (Válido: ruta en coche calculada y mostrada) ----------
    @Test
    fun HU18a_E01() {
        runBlocking {
            // GIVEN: hay conexión, los dos lugares están dados de alta, el
            // método (coche) es válido y la ruta es físicamente realizable
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true
            repoEnrutamiento.rutaPosible = true

            // WHEN: se solicita la ruta en coche entre ambos lugares
            val ruta = servicioRuta.obtenerRuta(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "coche"
            )

            // THEN: se obtiene el trayecto con su distancia y duración
            assertEquals("Playa de Burriana", ruta.origen)
            assertEquals("Castillo de Sagunto", ruta.destino)
            assertEquals("coche", ruta.metodoMovilidad)
            assertEquals(12.4, ruta.distanciaKm, 0.0001)
            assertEquals(18.0, ruta.duracionMinutos, 0.0001)
            // THEN: además llega el TRAZADO completo para dibujarlo en el mapa
            assertTrue(ruta.trazado.isNotEmpty())
            assertEquals(Coordenadas(39.8667, -0.0833), ruta.trazado.first())
            assertEquals(Coordenadas(39.6783, -0.2767), ruta.trazado.last())
        }
    }

    // ---------- HU18a-E02 (Inválido: lugares no dados de alta) ----------
    @Test
    fun HU18a_E02() {
        runBlocking {
            // GIVEN: hay conexión y el método es válido pero solo el origen
            // está dado de alta (el destino no existe en la BBDD)
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita la ruta hacia un lugar no registrado
            // THEN: NO se calcula → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo inexistente",
                        metodoMovilidad = "coche"
                    )
                }
            }
            // THEN: los lugares de la BBDD quedan intactos
            assertEquals(1, repoLugar.lugares.size)
        }
    }

    // ---------- HU18a-E03 (Inválido: método de movilidad no soportado) ----------
    @Test
    fun HU18a_E03() {
        runBlocking {
            // GIVEN: hay conexión y los dos lugares están dados de alta pero
            // se selecciona un método de movilidad no soportado
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita la ruta con un método inválido
            // THEN: NO se calcula → InvalidMobilityMethodException
            assertThrows(InvalidMobilityMethodException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "trolebus"
                    )
                }
            }
            // THEN: no se calcula ninguna ruta
            assertEquals(2, repoLugar.lugares.size)
        }
    }

    // ---------- HU18a-E04 (Inválido: trayecto irrealizable en coche) ----------
    @Test
    fun HU18a_E04() {
        runBlocking {
            // GIVEN: puntos dados de alta, método válido y conexión, pero es
            // físicamente imposible unirlos en coche (ej. cruzar un océano)
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true
            repoEnrutamiento.rutaPosible = false

            // WHEN: se solicita la ruta en coche
            // THEN: NO se calcula → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche"
                    )
                }
            }
        }
    }

    // ---------- HU18a-E05 (Inválido: sin conexión con la API de rutas) ----------
    @Test
    fun HU18a_E05() {
        runBlocking {
            // GIVEN: lugares dados de alta y método válido pero se pierde la
            // comunicación con la API de enrutamiento
            registrarLugares()
            repoEnrutamiento.conexionDisponible = false

            // WHEN: se solicita la ruta en coche
            // THEN: NO se calcula → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche"
                    )
                }
            }
        }
    }
}
