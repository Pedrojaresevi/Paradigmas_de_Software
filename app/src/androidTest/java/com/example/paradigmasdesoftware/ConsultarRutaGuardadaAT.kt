package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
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
 * Nota: el coste de combustible NO se almacena en la ruta guardada; se
 * calcula bajo demanda con la HU19 en el momento en que el usuario lo pide,
 * porque el precio de la gasolina cambia. Aquí se verifican las métricas
 * persistidas (trazado, distancia y duración) y que el coste se puede pedir
 * en ese mismo instante.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ConsultarRutaGuardadaAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoPrecio: InMemoryPrecioCombustibleRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoAut = InMemoryAutRepo()
        repoRuta = InMemoryRutaRepo()
        repoPrecio = InMemoryPrecioCombustibleRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            lugarInteresRepo = InMemoryLugarInteresRepo(),
            enrutamientoRepo = InMemoryEnrutamientoRepo(),
            autenticacionRepo = repoAut,
            precioCombustibleRepo = repoPrecio,
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun ruta() = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = 12.4,
        duracionMinutos = 18.0,
        trazado = listOf(
            Coordenadas(39.8667, -0.0833),
            Coordenadas(39.7764, -0.1731),
            Coordenadas(39.6783, -0.2767)
        )
    )

    private fun vehiculo() = Vehiculo(
        matricula = "1234ABC",
        marca = "Seat",
        modelo = "León",
        emailUsuario = "ana@uji.es"
    )

    /** Prepara el historial real del usuario en el repositorio. */
    private suspend fun guardarHistorial() {
        repoRuta.guardarRuta(
            RutaGuardada(
                nombre = "Ir a la playa",
                ruta = ruta(),
                emailUsuario = "ana@uji.es"
            )
        )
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
            // THEN: el trazado llega completo para poder dibujarlo en el mapa
            assertEquals(3, consulta.ruta.trazado.size)
            assertEquals(Coordenadas(39.8667, -0.0833), consulta.ruta.trazado.first())

            // THEN: el coste NO está guardado: se calcula BAJO DEMANDA con el
            // precio vigente en el momento de la consulta (el precio de la
            // gasolina fluctúa, por eso no se persiste con la ruta)
            val coste = servicioRuta.calcularCosteCombustible(
                vehiculo = vehiculo(),
                ruta = consulta.ruta,
                consumoMedioL100km = 7.0
            )
            assertNotNull(coste)
            // Se consultó la API de precios exactamente en ese instante
            assertEquals(1, repoPrecio.consultas)
            assertEquals(1.45, coste.precioPorLitro, 0.0001)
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

    // ---------- HU25-E04 (Inválido: la ruta es de otra persona) ----------
    @Test
    fun HU25_E04() {
        runBlocking {
            // GIVEN: sesión activa (ana@uji.es) y conexión, y en el
            // historial hay una ruta con ese nombre PERO ES DE OTRA PERSONA
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true
            repoRuta.guardarRuta(
                RutaGuardada(nombre = "Ir a la playa", ruta = ruta(), emailUsuario = "pedro@uji.es")
            )

            // WHEN: ana pide los detalles de "Ir a la playa", que no es suya
            // THEN: NO se consulta → NotAccountOwnerException (un null
            // silencioso no distinguiría de "no existe")
            assertThrows(NotAccountOwnerException::class.java) {
                runBlocking { servicioRuta.consultarRuta(nombre = "Ir a la playa") }
            }
            // Estado: la ruta de pedro sigue intacta en su historial
            assertEquals(1, repoRuta.rutasGuardadas.size)
            assertTrue(
                repoRuta.rutasGuardadas.any {
                    it.nombre == "Ir a la playa" && it.emailUsuario == "pedro@uji.es"
                }
            )
        }
    }
}
