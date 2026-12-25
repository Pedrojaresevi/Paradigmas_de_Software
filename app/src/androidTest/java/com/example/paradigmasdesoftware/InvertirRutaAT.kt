package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
import com.example.paradigmasdesoftware.excepciones.RoutePointsNotDefinedException
import com.example.paradigmasdesoftware.modelo.LugarInteres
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
 * Pruebas de aceptación de la HU27 (inversión de los puntos de origen y
 * destino para calcular la ruta de vuelta). Usa el doble en memoria
 * InMemoryRutaRepo: se ejecuta aislada de Firebase (patrón Repository). El
 * GIVEN prepara el estado real (puntos, conexión, sentido inverso) y el THEN
 * verifica la inversión o que un error no altera los puntos actuales.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class InvertirRutaAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(repoRuta)
    }

    private fun valencia() = LugarInteres(
        nombre = "Valencia",
        latitud = 39.4699,
        longitud = -0.3763,
        emailUsuario = "ana@uji.es"
    )

    private fun burriana() = LugarInteres(
        nombre = "Burriana",
        latitud = 39.8667,
        longitud = -0.0833,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU27-E01 (Válido: inversión y recálculo exitosos) ----------
    @Test
    fun HU27_E01() {
        runBlocking {
            // GIVEN: hay conexión, ambos puntos definidos y la vía admite el
            // sentido inverso
            repoRuta.guardarPuntos(valencia(), burriana())
            repoRuta.rutaInversaDisponible = true

            // WHEN: se solicita invertir la ruta
            val resultado = servicioRuta.invertirRuta()

            // THEN: la inversión se persiste con los puntos intercambiados
            assertTrue(resultado)
            assertEquals("Burriana", repoRuta.consultarOrigen()?.nombre)
            assertEquals("Valencia", repoRuta.consultarDestino()?.nombre)
        }
    }

    // ---------- HU27-E02 (Inválido: falta uno de los dos puntos) ----------
    @Test
    fun HU27_E02() {
        runBlocking {
            // GIVEN: hay conexión pero solo el origen está definido (destino vacío)
            repoRuta.guardarPuntos(valencia(), burriana())
            repoRuta.destino = null

            // WHEN: se solicita invertir la ruta
            // THEN: la inversión NO se realiza → RoutePointsNotDefinedException
            assertThrows(RoutePointsNotDefinedException::class.java) {
                runBlocking { servicioRuta.invertirRuta() }
            }
            // THEN: los puntos actuales no se alteran
            assertEquals("Valencia", repoRuta.consultarOrigen()?.nombre)
            assertEquals(null, repoRuta.consultarDestino())
        }
    }

    // ---------- HU27-E03 (Inválido: la ruta inversa no es posible) ----------
    @Test
    fun HU27_E03() {
        runBlocking {
            // GIVEN: hay conexión y ambos puntos definidos pero la vía NO admite
            // el sentido inverso (ej. sentido único)
            repoRuta.guardarPuntos(valencia(), burriana())
            repoRuta.rutaInversaDisponible = false

            // WHEN: se solicita invertir la ruta
            // THEN: la inversión NO se realiza → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking { servicioRuta.invertirRuta() }
            }
            // THEN: los puntos actuales no se alteran
            assertEquals("Valencia", repoRuta.consultarOrigen()?.nombre)
            assertEquals("Burriana", repoRuta.consultarDestino()?.nombre)
        }
    }

    // ---------- HU27-E04 (Inválido: sin conexión a la API de rutas) ----------
    @Test
    fun HU27_E04() {
        runBlocking {
            // GIVEN: NO hay conexión a la API de cálculo de rutas, con ambos
            // puntos definidos
            repoRuta.guardarPuntos(valencia(), burriana())
            repoRuta.conexionDisponible = false

            // WHEN: se solicita invertir la ruta
            // THEN: la inversión NO se realiza → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.invertirRuta() }
            }
            // THEN: los puntos actuales no se alteran (sin desincronizar)
            assertEquals("Valencia", repoRuta.consultarOrigen()?.nombre)
            assertEquals("Burriana", repoRuta.consultarDestino()?.nombre)
        }
    }
}
