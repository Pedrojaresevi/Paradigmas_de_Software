package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotFavoriteException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.TipoElemento
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.servicio.FavoritoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU31 (desmarcar un elemento — lugar de interés,
 * vehículo o ruta — como favorito). Usan dobles en memoria (InMemoryFavoritoRepo
 * e InMemoryAutRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (sesión, conexión, favorito) y
 * el THEN verifica que el elemento sale del listado de favoritos o que un error
 * no altera el estado.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class DesmarcarFavoritoAT {

    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioFavorito: FavoritoServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoFavorito = InMemoryFavoritoRepo()
        repoAuth = InMemoryAutRepo()
        servicioFavorito = FavoritoServicio(repoFavorito, repoAuth)
    }

    // ---------- HU31-E01 (Válido: desmarcado exitoso) ----------
    @Test
    fun HU31_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y el lugar está marcado
            // como favorito (primero del listado)
            repoAuth.sesionActiva = true
            repoFavorito.marcarFavorito(TipoElemento.LUGAR, "lugar-1")

            // WHEN: se solicita desmarcar el elemento
            val resultado = servicioFavorito.desmarcarFavorito(TipoElemento.LUGAR, "lugar-1")

            // THEN: el elemento se retira del listado de favoritos
            assertTrue(resultado)
            assertFalse(repoFavorito.esFavorito(TipoElemento.LUGAR, "lugar-1"))
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU31-E02 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU31_E02() {
        runBlocking {
            // GIVEN: hay sesión activa y el vehículo es favorito, pero NO hay
            // conexión a la BBDD
            repoAuth.sesionActiva = true
            repoFavorito.marcarFavorito(TipoElemento.VEHICULO, "vehiculo-1")
            repoFavorito.conexionDisponible = false

            // WHEN: se solicita desmarcar el elemento
            // THEN: la actualización NO se realiza → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito(TipoElemento.VEHICULO, "vehiculo-1") }
            }
            // THEN: el favorito no cambia (sin desincronización con el servidor)
            assertTrue(repoFavorito.esFavorito(TipoElemento.VEHICULO, "vehiculo-1"))
        }
    }

    // ---------- HU31-E03 (Inválido: el elemento no es favorito) ----------
    @Test
    fun HU31_E03() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión pero la ruta NO está marcada
            // como favorito
            repoAuth.sesionActiva = true

            // WHEN: se solicita desmarcar un elemento sin la marca
            // THEN: la solicitud NO se completa → NotFavoriteException
            assertThrows(NotFavoriteException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito(TipoElemento.RUTA, "ruta-1") }
            }
            // THEN: el estado del elemento no cambia
            assertFalse(repoFavorito.esFavorito(TipoElemento.RUTA, "ruta-1"))
        }
    }

    // ---------- HU31-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU31_E04() {
        runBlocking {
            // GIVEN: NO hay sesión activa pero el lugar es favorito
            repoAuth.sesionActiva = false
            repoFavorito.marcarFavorito(TipoElemento.LUGAR, "lugar-1")

            // WHEN: se solicita desmarcar el elemento
            // THEN: la modificación NO se realiza → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito(TipoElemento.LUGAR, "lugar-1") }
            }
            // THEN: el favorito no cambia (control de acceso)
            assertTrue(repoFavorito.esFavorito(TipoElemento.LUGAR, "lugar-1"))
        }
    }
}
