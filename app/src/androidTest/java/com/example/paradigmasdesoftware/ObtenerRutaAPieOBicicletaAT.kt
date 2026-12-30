package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidMobilityMethodException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU18b (obtener una ruta a pie o en bicicleta
 * entre dos lugares de interés para visualizarla en el mapa). Usan dobles en
 * memoria (InMemoryLugarInteresRepo, InMemoryRutaRepo e
 * InMemoryEnrutamientoRepo): se ejecutan de forma aislada de Firebase y de la
 * API de enrutamiento (patrón Repository). El GIVEN prepara el estado real
 * (conexión, lugares dados de alta, método de movilidad y viabilidad del
 * trayecto) y el THEN verifica la ruta calculada o que un error impide el
 * cálculo. Mismo SUT que la HU18a (RutaServicio.obtenerRuta) con los métodos
 * "a_pie" y "bicicleta".
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU18.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ObtenerRutaAPieOBicicletaAT {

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

    // ---------- HU18b-E01 (Válido: ruta a pie/bici calculada y mostrada) ----------
    @Test
    fun HU18b_E01() {
        runBlocking {
            // GIVEN: hay conexión, los dos lugares están dados de alta, el
            // método (a pie o en bicicleta) es válido y la ruta es realizable
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true
            repoEnrutamiento.rutaPosible = true

            // WHEN: se solicita la ruta andando y en bicicleta (los dos modos
            // de esta HU)
            val rutaAPie = servicioRuta.obtenerRuta(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "a_pie"
            )
            val rutaEnBici = servicioRuta.obtenerRuta(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "bicicleta"
            )

            // THEN: cada modo devuelve su trayecto con distancia y duración
            assertEquals("a_pie", rutaAPie.metodoMovilidad)
            assertEquals("Playa de Burriana", rutaAPie.origen)
            assertEquals("Castillo de Sagunto", rutaAPie.destino)
            assertEquals(12.4, rutaAPie.distanciaKm, 0.0001)
            assertEquals(18.0, rutaAPie.duracionMinutos, 0.0001)
            assertEquals("bicicleta", rutaEnBici.metodoMovilidad)
            assertEquals(12.4, rutaEnBici.distanciaKm, 0.0001)
            assertEquals(18.0, rutaEnBici.duracionMinutos, 0.0001)
        }
    }

    // ---------- HU18b-E02 (Inválido: lugares no dados de alta) ----------
    @Test
    fun HU18b_E02() {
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
                        metodoMovilidad = "a_pie"
                    )
                }
            }
            // THEN: los lugares de la BBDD quedan intactos
            assertEquals(1, repoLugar.lugares.size)
        }
    }

    // ---------- HU18b-E03 (Inválido: método de movilidad no soportado) ----------
    @Test
    fun HU18b_E03() {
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
                        metodoMovilidad = "patinete"
                    )
                }
            }
            // THEN: no se calcula ninguna ruta
            assertEquals(2, repoLugar.lugares.size)
        }
    }

    // ---------- HU18b-E04 (Inválido: trayecto irrealizable a pie/bici) ----------
    @Test
    fun HU18b_E04() {
        runBlocking {
            // GIVEN: puntos dados de alta, método válido y conexión, pero es
            // físicamente imposible unirlos andando (ej. sin sendero posible)
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true
            repoEnrutamiento.rutaPosible = false

            // WHEN: se solicita la ruta a pie
            // THEN: NO se calcula → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "a_pie"
                    )
                }
            }
        }
    }

    // ---------- HU18b-E05 (Inválido: sin conexión con la API de rutas) ----------
    @Test
    fun HU18b_E05() {
        runBlocking {
            // GIVEN: lugares dados de alta y método válido pero se pierde la
            // comunicación con la API de enrutamiento
            registrarLugares()
            repoEnrutamiento.conexionDisponible = false

            // WHEN: se solicita la ruta en bicicleta
            // THEN: NO se calcula → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRuta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "bicicleta"
                    )
                }
            }
        }
    }
}
