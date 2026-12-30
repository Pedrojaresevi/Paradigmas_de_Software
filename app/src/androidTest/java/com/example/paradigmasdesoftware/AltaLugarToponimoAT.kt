package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.ToponymNotFoundException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.modelo.Coordenadas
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
 * Pruebas de aceptación de la HU07 (alta de un lugar de interés por topónimo).
 * Usan dobles en memoria (InMemoryLugarInteresRepo, InMemoryAutRepo e
 * InMemoryGeocodificadorRepo): se ejecutan de forma aislada de Firebase y de
 * la API de geocoding (patrón Repository). El GIVEN prepara el estado real
 * (registro, sesión, topónimos) y el THEN verifica que un error no altera el
 * estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class AltaLugarToponimoAT {

    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var repoGeocodificador: InMemoryGeocodificadorRepo
    private lateinit var servicioLugar: LugarInteresServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y del geocodificador
        repoLugar = InMemoryLugarInteresRepo()
        repoAuth = InMemoryAutRepo()
        repoGeocodificador = InMemoryGeocodificadorRepo()
        servicioLugar = LugarInteresServicio(
            repoLugar,
            repoAuth,
            repoGeocodificador,
            mapaRepo = InMemoryMapaRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    // ---------- HU07-E01 (Válido: topónimo geocodificado con éxito) ----------
    @Test
    fun HU07_E01() {
        runBlocking {
            // GIVEN: hay un usuario registrado con sesión activa y el topónimo
            // existe en el servicio de geocodificación
            repoAuth.registrar("ana@uji.es", "Secreta123")
            repoAuth.sesionActiva = true
            repoGeocodificador.toponimos["Valencia"] = Coordenadas(39.4699, -0.3763)

            // WHEN: se solicita dar de alta el lugar por su topónimo
            servicioLugar.darAltaPorToponimo(
                emailUsuario = "ana@uji.es",
                toponimo = "Valencia"
            )

            // THEN: el lugar se geocodifica y queda registrado en la BBDD
            assertTrue(repoLugar.lugares.containsKey(claveLugar("ana@uji.es", "Valencia")))
            val guardado = repoLugar.lugares.getValue(claveLugar("ana@uji.es", "Valencia"))
            assertEquals(39.4699, guardado.latitud, 0.0001)
            assertEquals(-0.3763, guardado.longitud, 0.0001)
            assertEquals("ana@uji.es", guardado.emailUsuario)
        }
    }

    // ---------- HU07-E02 (Inválido: topónimo sin resultados) ----------
    @Test
    fun HU07_E02() {
        runBlocking {
            // GIVEN: hay un usuario registrado con sesión activa pero el
            // topónimo no corresponde a ninguna ubicación real
            repoAuth.registrar("ana@uji.es", "Secreta123")
            repoAuth.sesionActiva = true
            repoGeocodificador.toponimos["Valencia"] = Coordenadas(39.4699, -0.3763)

            // WHEN: se solicita dar de alta un topónimo inexistente
            // THEN: el lugar NO se da de alta → ToponymNotFoundException
            assertThrows(ToponymNotFoundException::class.java) {
                runBlocking {
                    servicioLugar.darAltaPorToponimo(
                        emailUsuario = "ana@uji.es",
                        toponimo = "CiudadInexistente"
                    )
                }
            }
            // THEN: no se almacenó ningún lugar (el estado no se altera)
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }

    // ---------- HU07-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU07_E03() {
        runBlocking {
            // GIVEN: el usuario está registrado pero NO hay sesión activa
            repoAuth.registrar("ana@uji.es", "Secreta123")
            repoAuth.sesionActiva = false
            repoGeocodificador.toponimos["Valencia"] = Coordenadas(39.4699, -0.3763)

            // WHEN: se solicita dar de alta el lugar por topónimo
            // THEN: el lugar NO se da de alta → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking {
                    servicioLugar.darAltaPorToponimo(
                        emailUsuario = "ana@uji.es",
                        toponimo = "Valencia"
                    )
                }
            }
            // THEN: no se almacenó ningún lugar (el estado no se altera)
            assertTrue(repoLugar.lugares.isEmpty())
        }
    }

    // ---------- HU07-E04 (Inválido: usuario no registrado) ----------
    @Test
    fun HU07_E04() {
        // GIVEN: NO hay ningún usuario registrado con ese email
        // (el repositorio de autenticación está vacío)

        // WHEN: se solicita dar de alta el lugar por topónimo
        // THEN: el lugar NO se da de alta → UserNotFoundException
        assertThrows(UserNotFoundException::class.java) {
            runBlocking {
                servicioLugar.darAltaPorToponimo(
                    emailUsuario = "nadie@uji.es",
                    toponimo = "Valencia"
                )
            }
        }
        // THEN: no se almacenó ningún lugar (el estado no se altera)
        assertTrue(repoLugar.lugares.isEmpty())
    }
}
