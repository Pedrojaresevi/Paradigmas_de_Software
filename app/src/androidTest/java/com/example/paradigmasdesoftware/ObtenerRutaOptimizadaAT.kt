package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.MapServiceUnavailableException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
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
 * Pruebas de aceptación de la HU21a (conocer la ruta más rápida y más corta
 * entre dos puntos). Usan dobles en memoria (InMemoryAutRepo,
 * InMemoryLugarInteresRepo, InMemoryRutaRepo e InMemoryEnrutamientoRepo): se
 * ejecutan de forma aislada de Firebase y de la API de enrutamiento (patrón
 * Repository). El GIVEN prepara el estado real (sesión, lugares dados de alta
 * y disponibilidad de la API) y el THEN verifica la ruta optimizada según el
 * criterio elegido o que un error impide el cálculo.
 *
 * Nota: la HU21b (ruta más económica) vive en ObtenerRutaEconomicaAT.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ObtenerRutaOptimizadaAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoEnrutamiento: InMemoryEnrutamientoRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y de la API
        repoAut = InMemoryAutRepo()
        repoLugar = InMemoryLugarInteresRepo()
        repoRuta = InMemoryRutaRepo()
        repoEnrutamiento = InMemoryEnrutamientoRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            repoLugar,
            repoEnrutamiento,
            autenticacionRepo = repoAut,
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

    // ---------- HU21a-E01 (Válido: ruta optimizada según el criterio) ----------
    @Test
    fun HU21a_E01() {
        runBlocking {
            // GIVEN: sesión activa, origen y destino válidos definidos y la
            // API de enrutamiento disponible
            repoAut.sesionActiva = true
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita la ruta más rápida entre ambos puntos
            val rapida = servicioRuta.obtenerRutaOptimizada(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "coche",
                criterio = "rapida"
            )

            // THEN: se calcula la ruta optimizada (la más rápida: menor duración)
            assertEquals("Playa de Burriana", rapida.origen)
            assertEquals("Castillo de Sagunto", rapida.destino)
            assertEquals("coche", rapida.metodoMovilidad)
            assertEquals(15.0, rapida.duracionMinutos, 0.0001)

            // WHEN: se solicita la ruta más corta entre ambos puntos
            val corta = servicioRuta.obtenerRutaOptimizada(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "coche",
                criterio = "corta"
            )

            // THEN: se calcula la ruta optimizada (la más corta: menor distancia)
            assertEquals("Playa de Burriana", corta.origen)
            assertEquals("Castillo de Sagunto", corta.destino)
            assertEquals(9.8, corta.distanciaKm, 0.0001)
        }
    }

    // ---------- HU21a-E02 (Inválido: API de cálculo de rutas caída) ----------
    @Test
    fun HU21a_E02() {
        runBlocking {
            // GIVEN: sesión activa y puntos válidos definidos pero la API de
            // cálculo de rutas no se encuentra disponible
            repoAut.sesionActiva = true
            registrarLugares()
            repoEnrutamiento.conexionDisponible = false

            // WHEN: se solicita la optimización de la ruta
            // THEN: NO se calcula → MapServiceUnavailableException
            assertThrows(MapServiceUnavailableException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRutaOptimizada(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche",
                        criterio = "rapida"
                    )
                }
            }
            // Estado: los lugares de la BBDD quedan intactos
            assertEquals(2, repoLugar.lugares.size)
        }
    }

    // ---------- HU21a-E03 (Inválido: origen o destino no definidos bien) ----------
    @Test
    fun HU21a_E03() {
        runBlocking {
            // GIVEN: sesión activa y API disponible pero se solicita la
            // optimización sin definir correctamente el punto de destino
            repoAut.sesionActiva = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita la ruta hacia un lugar no definido
            // THEN: NO se calcula → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRutaOptimizada(
                        origen = "Playa de Burriana",
                        destino = "Castillo inexistente",
                        metodoMovilidad = "coche",
                        criterio = "corta"
                    )
                }
            }
            // Estado: no se selecciona ningún punto inválido
            assertEquals(1, repoLugar.lugares.size)
        }
    }

    // ---------- HU21a-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU21a_E04() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita el cálculo de la ruta optimizada
            // THEN: NO se calcula → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRutaOptimizada(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche",
                        criterio = "rapida"
                    )
                }
            }
            // Estado: no se selecciona ningún punto sin autenticar
            assertEquals(2, repoLugar.lugares.size)
        }
    }
}
