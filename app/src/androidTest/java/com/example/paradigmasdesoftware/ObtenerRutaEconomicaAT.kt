package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.MapServiceUnavailableException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Vehiculo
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
 * Pruebas de aceptación de la HU21b (conocer la ruta más económica entre dos
 * puntos). Usan dobles en memoria (InMemoryAutRepo, InMemoryLugarInteresRepo,
 * InMemoryRutaRepo, InMemoryEnrutamientoRepo e InMemoryPrecioCombustibleRepo):
 * se ejecutan de forma aislada de Firebase y de las APIs de enrutamiento y de
 * precios de combustible (patrón Repository). El GIVEN prepara el estado real
 * (sesión, lugares dados de alta, disponibilidad de las APIs y precio del
 * combustible) y el THEN verifica que se devuelve la alternativa de menor
 * coste o que un error impide el cálculo.
 *
 * Nota: la HU21a (ruta más rápida y más corta) vive en ObtenerRutaOptimizadaAT.
 * El coste de cada alternativa se calcula con la fórmula de la HU19
 * (distancia x consumo medio x precio del combustible).
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ObtenerRutaEconomicaAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoEnrutamiento: InMemoryEnrutamientoRepo
    private lateinit var repoPrecio: InMemoryPrecioCombustibleRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y de las APIs
        repoAut = InMemoryAutRepo()
        repoLugar = InMemoryLugarInteresRepo()
        repoRuta = InMemoryRutaRepo()
        repoEnrutamiento = InMemoryEnrutamientoRepo()
        repoPrecio = InMemoryPrecioCombustibleRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            repoLugar,
            repoEnrutamiento,
            repoAut,
            repoPrecio,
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

    // ---------- HU21b-E01 (Válido: ruta más económica devuelta) ----------
    @Test
    fun HU21b_E01() {
        runBlocking {
            // GIVEN: sesión activa, origen y destino válidos definidos y la
            // API de cálculo de rutas disponible con precio de combustible
            repoAut.sesionActiva = true
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true
            repoPrecio.precioDisponible = 1.45

            // WHEN: se solicita la ruta más económica entre ambos puntos
            val economica = servicioRuta.obtenerRutaEconomica(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "coche",
                consumoMedioL100km = 7.0
            )

            // THEN: se devuelve la alternativa de menor coste (la de 9.8 km
            // consume menos litros que la de 12.4 km al mismo precio)
            assertEquals("Playa de Burriana", economica.origen)
            assertEquals("Castillo de Sagunto", economica.destino)
            assertEquals("coche", economica.metodoMovilidad)
            assertEquals(9.8, economica.distanciaKm, 0.0001)
            // Estado: la selección consulta el precio real del combustible
            // (API de precios de Minetur) EXACTAMENTE UNA VEZ, no solo la
            // distancia: sin precio no hay forma de saber cuál sale más barata
            assertEquals(1, repoPrecio.consultas)

            // THEN: el coste de la alternativa elegida es el de la fórmula de
            // la HU19 (distancia x consumo x precio) y es MENOR que el de la
            // alternativa de 12.4 km, que es la que se descarta
            val vehiculo = Vehiculo(
                matricula = "1234ABC",
                marca = "Seat",
                modelo = "León",
                emailUsuario = "ana@uji.es"
            )
            val costeElegido = servicioRuta.calcularCosteCombustible(
                vehiculo = vehiculo,
                ruta = economica,
                consumoMedioL100km = 7.0
            )
            val costeDescartado = servicioRuta.calcularCosteCombustible(
                vehiculo = vehiculo,
                ruta = economica.copy(distanciaKm = 12.4),
                consumoMedioL100km = 7.0
            )
            assertEquals(9.8 * 7.0 / 100 * 1.45, costeElegido.costeEuros, 0.0001)
            assertEquals(12.4 * 7.0 / 100 * 1.45, costeDescartado.costeEuros, 0.0001)
            assertTrue(costeElegido.costeEuros < costeDescartado.costeEuros)
        }
    }

    // ---------- HU21b-E02 (Inválido: API de cálculo de rutas caída) ----------
    @Test
    fun HU21b_E02() {
        runBlocking {
            // GIVEN: sesión activa y puntos válidos definidos pero la API de
            // cálculo de rutas no se encuentra disponible
            repoAut.sesionActiva = true
            registrarLugares()
            repoEnrutamiento.conexionDisponible = false

            // WHEN: se solicita la optimización económica de la ruta
            // THEN: NO se calcula → MapServiceUnavailableException
            assertThrows(MapServiceUnavailableException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRutaEconomica(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche",
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: los lugares de la BBDD quedan intactos
            assertEquals(2, repoLugar.lugares.size)
        }
    }

    // ---------- HU21b-E03 (Inválido: origen o destino no definidos bien) ----------
    @Test
    fun HU21b_E03() {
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
                    servicioRuta.obtenerRutaEconomica(
                        origen = "Playa de Burriana",
                        destino = "Castillo inexistente",
                        metodoMovilidad = "coche",
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: no se selecciona ningún punto inválido
            assertEquals(1, repoLugar.lugares.size)
        }
    }

    // ---------- HU21b-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU21b_E04() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            registrarLugares()
            repoEnrutamiento.conexionDisponible = true

            // WHEN: se solicita el cálculo de la ruta económica
            // THEN: NO se calcula → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking {
                    servicioRuta.obtenerRutaEconomica(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche",
                        consumoMedioL100km = 7.0
                    )
                }
            }
            // Estado: no se selecciona ningún punto sin autenticar
            assertEquals(2, repoLugar.lugares.size)
        }
    }
}
