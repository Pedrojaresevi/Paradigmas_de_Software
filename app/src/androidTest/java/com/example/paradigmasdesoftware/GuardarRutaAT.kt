package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidRouteDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.repositorio.EMAIL_SESION_PRUEBA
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
 * Pruebas de aceptación de la HU22 (guardar una ruta calculada en el perfil
 * del usuario para visualizarla más adelante). Usan dobles en memoria
 * (InMemoryRutaRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (conexión, ruta calculada y
 * nombre) y el THEN verifica que la ruta quedó persistida o que un error
 * impide el guardado sin tocar el repositorio.
 *
 * La sesión NO se valida en los escenarios de la HU22, pero el GIVEN del
 * caso válido sí la activa: el Then del PDF guarda la ruta "en la cuenta del
 * usuario", y el dueño lo decide la sesión.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class GuardarRutaAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repoRuta = InMemoryRutaRepo()
        repoAut = InMemoryAutRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            lugarInteresRepo = InMemoryLugarInteresRepo(),
            enrutamientoRepo = InMemoryEnrutamientoRepo(),
            autenticacionRepo = repoAut,
            precioCombustibleRepo = InMemoryPrecioCombustibleRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun rutaCalculada(distanciaKm: Double = 12.4) = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = distanciaKm,
        duracionMinutos = 18.0
    )

    // ---------- HU22-E01 (Válido: ruta guardada con éxito) ----------
    @Test
    fun HU22_E01() {
        runBlocking {
            // GIVEN: hay sesión activa (el usuario es ana@uji.es), hay
            // conexión con la BBDD, existe una ruta calculada válida y se
            // ingresa un nombre válido
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true

            // WHEN: se guarda la ruta con su nombre
            val guardada = servicioRuta.guardarRuta(
                nombre = "Ir a la playa",
                ruta = rutaCalculada()
            )

            // THEN: el guardado se confirma y la ruta queda persistida
            assertEquals(true, guardada)
            assertEquals(1, repoRuta.rutasGuardadas.size)
            assertEquals("Ir a la playa", repoRuta.rutasGuardadas[0].nombre)
            assertEquals("Playa de Burriana", repoRuta.rutasGuardadas[0].ruta.origen)
            assertEquals(12.4, repoRuta.rutasGuardadas[0].ruta.distanciaKm, 0.0001)
            // THEN: y queda guardada EN LA CUENTA DEL USUARIO (el Then del
            // PDF: "almacena la ruta ... en la cuenta del usuario"), no suelta
            assertEquals(EMAIL_SESION_PRUEBA, repoRuta.rutasGuardadas[0].emailUsuario)
        }
    }

    // ---------- HU22-E02 (Inválido: sin nombre/datos obligatorios) ----------
    @Test
    fun HU22_E02() {
        runBlocking {
            // GIVEN: hay conexión y la ruta calculada es válida pero se
            // intenta guardar sin nombre
            repoRuta.conexionDisponible = true

            // WHEN: se solicita el guardado con el nombre vacío
            // THEN: NO se guarda → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking {
                    servicioRuta.guardarRuta(nombre = "", ruta = rutaCalculada())
                }
            }
            // Estado: ninguna ruta anónima quedó persistida
            assertEquals(0, repoRuta.rutasGuardadas.size)
        }
    }

    // ---------- HU22-E03 (Inválido: sin ruta calculada previa) ----------
    @Test
    fun HU22_E03() {
        runBlocking {
            // GIVEN: hay conexión pero no se ha calculado previamente una
            // ruta válida
            repoRuta.conexionDisponible = true

            // WHEN: se solicita el guardado sin ruta
            // THEN: NO se guarda → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking {
                    servicioRuta.guardarRuta(nombre = "Ir a la playa", ruta = null)
                }
            }
            // WHEN: se solicita el guardado con una ruta sin distancia
            // THEN: NO se guarda → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking {
                    servicioRuta.guardarRuta(
                        nombre = "Ir a la playa",
                        ruta = rutaCalculada(distanciaKm = 0.0)
                    )
                }
            }
            // Estado: no se guardó ninguna referencia de ruta inexistente
            assertEquals(0, repoRuta.rutasGuardadas.size)
        }
    }

    // ---------- HU22-E04 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU22_E04() {
        runBlocking {
            // GIVEN: los datos de la ruta son válidos pero falla la
            // comunicación con la base de datos
            repoRuta.conexionDisponible = false

            // WHEN: se solicita el guardado
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioRuta.guardarRuta(
                        nombre = "Ir a la playa",
                        ruta = rutaCalculada()
                    )
                }
            }
            // Estado: la ruta no se persistió y la conexión sigue caída
            assertEquals(0, repoRuta.rutasGuardadas.size)
            assertEquals(false, repoRuta.conexionDisponible)
        }
    }
}
