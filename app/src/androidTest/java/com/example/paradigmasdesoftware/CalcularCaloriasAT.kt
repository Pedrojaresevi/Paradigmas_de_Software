package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidRouteDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryEnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryPrecioCombustibleRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU20 (calorías de una ruta a pie o en
 * bicicleta). Usan dobles en memoria (InMemoryRutaRepo): se ejecutan de forma
 * aislada de Firebase y del servidor (patrón Repository). El GIVEN prepara el
 * estado real (conexión, ruta/distancia disponible y método de movilidad) y
 * el THEN verifica las calorías estimadas o que un error impide el cálculo.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU20.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class CalcularCaloriasAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado del servidor
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            lugarInteresRepo = InMemoryLugarInteresRepo(),
            enrutamientoRepo = InMemoryEnrutamientoRepo(),
            autenticacionRepo = InMemoryAutRepo(),
            precioCombustibleRepo = InMemoryPrecioCombustibleRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun ruta(metodoMovilidad: String, distanciaKm: Double = 12.4) = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = metodoMovilidad,
        distanciaKm = distanciaKm,
        duracionMinutos = 18.0
    )

    // ---------- HU20-E01 (Válido: calorías calculadas a pie y en bici) ----------
    @Test
    fun HU20_E01() {
        runBlocking {
            // GIVEN: hay conexión, la ruta/distancia está disponible y el
            // método seleccionado es a pie o en bicicleta
            repoRuta.conexionDisponible = true

            // WHEN: se estima el esfuerzo de la misma ruta andando y en bici
            val aPie = servicioRuta.calcularCalorias(ruta("a_pie"))
            val enBici = servicioRuta.calcularCalorias(ruta("bicicleta"))

            // THEN: cada método devuelve su estimación de calorías
            assertNotNull(aPie)
            assertEquals(12.4 * 55.0, aPie!!.kcal, 0.0001)
            assertEquals("a_pie", aPie.metodoMovilidad)
            assertEquals(12.4, aPie.distanciaKm, 0.0001)
            assertNotNull(enBici)
            assertEquals(12.4 * 28.0, enBici!!.kcal, 0.0001)
            assertEquals("bicicleta", enBici.metodoMovilidad)
            // Estado: el repositorio no queda alterado por el cálculo
            assertEquals(null, repoRuta.consultarVehiculoPorDefecto("ana@uji.es"))
        }
    }

    // ---------- HU20-E02 (Válido: método a motor → sin métrica de esfuerzo) ----------
    @Test
    fun HU20_E02() {
        runBlocking {
            // GIVEN: hay conexión y ruta disponible pero el método
            // seleccionado no es ni a pie ni en bicicleta (vehículo a motor)
            repoRuta.conexionDisponible = true

            // WHEN: se solicita la estimación de esfuerzo de una ruta en coche
            val resultado = servicioRuta.calcularCalorias(ruta("coche"))

            // THEN: no aplica la métrica → sin calorías y sin error
            assertNull(resultado)
            // Estado: la ruta queda intacta
            assertEquals(12.4, ruta("coche").distanciaKm, 0.0001)
            assertEquals(null, repoRuta.consultarVehiculoPorDefecto("ana@uji.es"))
        }
    }

    // ---------- HU20-E03 (Inválido: sin ruta o distancia definida) ----------
    @Test
    fun HU20_E03() {
        runBlocking {
            // GIVEN: hay conexión y el método es a pie pero no existe una
            // ruta o distancia sobre la cual calcular
            repoRuta.conexionDisponible = true

            // WHEN: se solicita la estimación sin ruta
            // THEN: NO se calcula → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking { servicioRuta.calcularCalorias(null) }
            }
            // WHEN: se solicita la estimación con una distancia nula
            // THEN: NO se calcula → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking { servicioRuta.calcularCalorias(ruta("a_pie", distanciaKm = 0.0)) }
            }
            // Estado: nada se persistió en el repositorio
            assertEquals(null, repoRuta.consultarVehiculoPorDefecto("ana@uji.es"))
        }
    }

    // ---------- HU20-E04 (Inválido: sin conexión con el servidor) ----------
    @Test
    fun HU20_E04() {
        runBlocking {
            // GIVEN: la ruta está disponible pero falla la conexión con el
            // servidor o la BBDD
            repoRuta.conexionDisponible = false

            // WHEN: se solicita la estimación de esfuerzo
            // THEN: NO se calcula → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.calcularCalorias(ruta("a_pie")) }
            }
            // Estado: la conexión sigue caída (nada la alteró)
            assertEquals(false, repoRuta.conexionDisponible)
            assertEquals(null, repoRuta.consultarVehiculoPorDefecto("ana@uji.es"))
        }
    }
}
