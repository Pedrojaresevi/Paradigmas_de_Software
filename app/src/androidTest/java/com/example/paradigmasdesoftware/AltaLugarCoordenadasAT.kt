package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.repositorio.claveLugar
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryMapaRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU06 (alta de un lugar de interés por coordenadas).
 * Usan dobles en memoria (InMemoryLugarInteresRepo e InMemoryAutRepo): se
 * ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN prepara
 * el estado real (sesión, lugares) y el THEN verifica que un error no altera
 * el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class AltaLugarCoordenadasAT {

    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioLugar: LugarInteresServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoLugar = InMemoryLugarInteresRepo()
        repoAuth = InMemoryAutRepo()
        servicioLugar = LugarInteresServicio(
            repoLugar,
            repoAuth,
            geocodificadorRepo = InMemoryGeocodificadorRepo(),
            mapaRepo = InMemoryMapaRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    // ---------- HU06-E01 (Válido: alta con coordenadas válidas) ----------
    @Test
    fun HU06_E01() {
        runBlocking {
            // GIVEN: hay un usuario registrado con sesión activa
            repoAuth.sesionActiva = true

            // WHEN: se solicita dar de alta un lugar con coordenadas válidas
            val lugar = servicioLugar.darAltaPorCoordenadas(
                emailUsuario = "ana@uji.es",
                nombre = "Ciudad de las Artes",
                latitud = 39.4545,
                longitud = -0.3522
            )

            // THEN: el lugar se da de alta y queda registrado en la BBDD
            assertTrue(repoLugar.lugares.containsKey(claveLugar("ana@uji.es", "Ciudad de las Artes")))
            val guardado = repoLugar.lugares.getValue(claveLugar("ana@uji.es", "Ciudad de las Artes"))
            assertEquals(39.4545, guardado.latitud, 0.0001)
            assertEquals(-0.3522, guardado.longitud, 0.0001)
            assertEquals("ana@uji.es", guardado.emailUsuario)
            assertEquals("Ciudad de las Artes", lugar.nombre)
        }
    }

    // ---------- HU06-E02 (Inválido: coordenadas fuera de límites) ----------
    @Test
    fun HU06_E02() {
        // GIVEN: hay un usuario registrado con sesión activa
        repoAuth.sesionActiva = true

        // WHEN: se solicita dar de alta un lugar con coordenadas inválidas
        // THEN: el lugar NO se da de alta → InvalidCoordinatesException
        assertThrows(InvalidCoordinatesException::class.java) {
            runBlocking {
                servicioLugar.darAltaPorCoordenadas(
                    emailUsuario = "ana@uji.es",
                    nombre = "Lugar inválido",
                    latitud = 120.0, // fuera de -90..90
                    longitud = -0.3522
                )
            }
        }
        // THEN: no se almacenó ningún lugar (el estado no se altera)
        assertTrue(repoLugar.lugares.isEmpty())
    }

    // ---------- HU06-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU06_E03() {
        // GIVEN: el usuario está registrado pero NO hay sesión activa
        repoAuth.sesionActiva = false

        // WHEN: se solicita dar de alta un lugar
        // THEN: el lugar NO se da de alta → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking {
                servicioLugar.darAltaPorCoordenadas(
                    emailUsuario = "ana@uji.es",
                    nombre = "Ciudad de las Artes",
                    latitud = 39.4545,
                    longitud = -0.3522
                )
            }
        }
        // THEN: no se almacenó ningún lugar (el estado no se altera)
        assertTrue(repoLugar.lugares.isEmpty())
    }

    // ---------- HU06-E04 (Inválido: el lugar es para otra cuenta) ----------
    @Test
    fun HU06_E04() {
        // GIVEN: hay sesión activa (ana@uji.es), coordenadas válidas y
        // conexión, pero se pide el alta A NOMBRE DE OTRA PERSONA
        repoAuth.sesionActiva = true

        // WHEN: se solicita dar de alta un lugar con el correo de otra cuenta
        // THEN: el lugar NO se da de alta → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking {
                servicioLugar.darAltaPorCoordenadas(
                    emailUsuario = "pedroJ@gmail.com",
                    nombre = "Ciudad de las Artes",
                    latitud = 39.4545,
                    longitud = -0.3522
                )
            }
        }
        // THEN: no se almacenó ningún lugar (el estado no se altera)
        assertTrue(repoLugar.lugares.isEmpty())
    }
}
