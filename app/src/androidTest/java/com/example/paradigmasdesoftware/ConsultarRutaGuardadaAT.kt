package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU25 (consultar la información de una ruta
 * guardada para visualizar su trazado y métricas). Usan dobles en memoria
 * (InMemoryAutRepo e InMemoryRutaRepo): se ejecutan de forma aislada de
 * Firebase (patrón Repository). El GIVEN prepara el estado real (sesión,
 * conexión y ruta guardada) y el THEN verifica la información devuelta o que
 * un error impide la consulta sin tocar el repositorio.
 *
 * Nota: el coste de combustible no se almacena en la ruta guardada; se
 * calcula bajo demanda con la HU19. Aquí se verifican las métricas persistidas
 * (trazado, distancia y duración).
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ConsultarRutaGuardadaAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoAut = InMemoryAutRepo()
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(repoRuta, autenticacionRepo = repoAut)
    }

    private fun ruta() = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = 12.4,
        duracionMinutos = 18.0
    )

    /** Prepara el historial real del usuario en el repositorio. */
    private suspend fun guardarHistorial() {
        repoRuta.guardarRuta(RutaGuardada(nombre = "Ir a la playa", ruta = ruta()))
    }

    // ---------- HU25-E01 (Válido: información completa recuperada) ----------
    @Test
    fun HU25_E01() {
        runBlocking {
            // GIVEN: sesión activa, la ruta guardada existe en la BBDD y la
            // conexión funciona
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true
            guardarHistorial()

            // WHEN: se consulta la información de la ruta guardada
            val consulta = servicioRuta.consultarRuta(nombre = "Ir a la playa")

            // THEN: se recuperan el trazado y todas las métricas de la ruta
            assertNotNull(consulta)
            assertEquals("Ir a la playa", consulta!!.nombre)
            assertEquals("Playa de Burriana", consulta.ruta.origen)
            assertEquals("Castillo de Sagunto", consulta.ruta.destino)
            assertEquals("coche", consulta.ruta.metodoMovilidad)
            assertEquals(12.4, consulta.ruta.distanciaKm, 0.0001)
            assertEquals(18.0, consulta.ruta.duracionMinutos, 0.0001)
        }
    }

    // ---------- HU25-E02 (Inválido: fallo de comunicación con la BBDD) ----------
    @Test
    fun HU25_E02() {
        runBlocking {
            // GIVEN: sesión activa y la ruta existe pero ocurre un fallo de
            // comunicación con la base de datos
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = false
            guardarHistorial()

            // WHEN: se solicita la consulta de detalles de la ruta
            // THEN: NO se consulta → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.consultarRuta(nombre = "Ir a la playa") }
            }
            // Estado: la ruta guardada sigue intacta en la BBDD
            assertEquals(1, repoRuta.rutasGuardadas.size)
        }
    }

    // ---------- HU25-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU25_E03() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoRuta.conexionDisponible = true
            guardarHistorial()

            // WHEN: se solicita la vista detallada de una ruta guardada
            // THEN: NO se consulta → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioRuta.consultarRuta(nombre = "Ir a la playa") }
            }
            // Estado: el historial queda intacto
            assertEquals(1, repoRuta.rutasGuardadas.size)
        }
    }
}
