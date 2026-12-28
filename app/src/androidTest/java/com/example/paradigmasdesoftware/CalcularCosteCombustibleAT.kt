package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.FuelPriceNotAvailableException
import com.example.paradigmasdesoftware.excepciones.InvalidRouteDataException
import com.example.paradigmasdesoftware.excepciones.InvalidVehicleDataException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.Vehiculo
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
 * Pruebas de aceptación de la HU19 (coste de combustible de una ruta en
 * coche). Usan dobles en memoria (InMemoryAutRepo, InMemoryRutaRepo,
 * InMemoryLugarInteresRepo, InMemoryEnrutamientoRepo e
 * InMemoryPrecioCombustibleRepo): se ejecutan de forma aislada de Firebase y
 * de la API de precios de combustible (patrón Repository). El GIVEN prepara
 * el estado real (sesión, vehículo, ruta y disponibilidad de la API) y el
 * THEN verifica el coste calculado o que un error impide el cálculo.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class CalcularCosteCombustibleAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoPrecio: InMemoryPrecioCombustibleRepo
    private lateinit var servicioRuta: RutaServicio

    private val vehiculo = Vehiculo(matricula = "1234ABC", marca = "Seat", modelo = "Ibiza")

    private val ruta = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = 12.4,
        duracionMinutos = 18.0
    )

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y de la API
        repoAut = InMemoryAutRepo()
        repoRuta = InMemoryRutaRepo()
        repoPrecio = InMemoryPrecioCombustibleRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            InMemoryLugarInteresRepo(),
            InMemoryEnrutamientoRepo(),
            repoAut,
            repoPrecio,
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    // ---------- HU19-E01 (Válido: coste calculado con API disponible) ----------
    @Test
    fun HU19_E01() {
        runBlocking {
            // GIVEN: sesión activa, vehículo y ruta válidos y API de precios disponible
            repoAut.sesionActiva = true
            repoPrecio.precioDisponible = 1.45

            // WHEN: se solicita el coste de combustible de la ruta en coche
            val coste = servicioRuta.calcularCosteCombustible(
                vehiculo = vehiculo,
                ruta = ruta,
                consumoMedioL100km = 7.0
            )

            // THEN: consumo y coste estimados según la API de precios
            val litrosEsperados = 12.4 * 7.0 / 100
            assertEquals(litrosEsperados, coste.litrosConsumidos, 0.0001)
            assertEquals(litrosEsperados * 1.45, coste.costeEuros, 0.0001)
            assertEquals(1.45, coste.precioPorLitro, 0.0001)
            // Estado: la API de precios se consultó una sola vez
            assertEquals(1, repoPrecio.consultas)
        }
    }

    // ---------- HU19-E02 (Inválido: API de precios no responde) ----------
    @Test
    fun HU19_E02() {
        runBlocking {
            // GIVEN: sesión activa y datos correctos pero la API de precios
            // de combustible no responde
            repoAut.sesionActiva = true
            repoPrecio.precioDisponible = null

            // WHEN: se solicita el coste de combustible
            // THEN: NO se calcula → FuelPriceNotAvailableException
            assertThrows(FuelPriceNotAvailableException::class.java) {
                runBlocking {
                    servicioRuta.calcularCosteCombustible(
                        vehiculo = vehiculo,
                        ruta = ruta,
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: la API fue consultada y siguió sin responder
            assertEquals(1, repoPrecio.consultas)
            assertEquals(null, repoPrecio.precioDisponible)
        }
    }

    // ---------- HU19-E03 (Inválido: vehículo o ruta no válidos) ----------
    @Test
    fun HU19_E03() {
        runBlocking {
            // GIVEN: sesión activa pero sin vehículo válido seleccionado
            // o con la ruta mal definida
            repoAut.sesionActiva = true

            // WHEN: se solicita el coste sin vehículo válido
            // THEN: NO se calcula → InvalidVehicleDataException
            assertThrows(InvalidVehicleDataException::class.java) {
                runBlocking {
                    servicioRuta.calcularCosteCombustible(
                        vehiculo = null,
                        ruta = ruta,
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // WHEN: se solicita el coste con la ruta mal definida
            // THEN: NO se calcula → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking {
                    servicioRuta.calcularCosteCombustible(
                        vehiculo = vehiculo,
                        ruta = null,
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: la API de precios no se llegó a consultar
            assertEquals(0, repoPrecio.consultas)
        }
    }

    // ---------- HU19-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU19_E04() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false

            // WHEN: se solicita el coste de combustible
            // THEN: NO se calcula → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking {
                    servicioRuta.calcularCosteCombustible(
                        vehiculo = vehiculo,
                        ruta = ruta,
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: la API de precios no se llegó a consultar (la sesión
            // se valida antes que cualquier otro dato)
            assertEquals(0, repoPrecio.consultas)
        }
    }
}
