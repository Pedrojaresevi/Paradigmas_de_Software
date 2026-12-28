package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotFavoriteException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.servicio.FavoritoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU29 (desmarcar un elemento — lugar de
 * interés, vehículo o ruta — como favorito para quitarlo del inicio del
 * listado). Usan dobles en memoria (InMemoryFavoritoRepo e InMemoryAutRepo):
 * se ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN
 * prepara el estado real (sesión, elemento ya marcado como favorito y
 * conexión) y el THEN verifica que la marca se retira o que un error la
 * deja intacta sin desincronizar el servidor.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class DesmarcarFavoritoAT {

    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var servicioFavorito: FavoritoServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoFavorito = InMemoryFavoritoRepo()
        repoAut = InMemoryAutRepo()
        servicioFavorito = FavoritoServicio(repoFavorito, autenticacionRepo = repoAut)
    }

    /** Prepara el estado real: los tres tipos ya marcados como favoritos. */
    private suspend fun marcarFavoritosPrevios() {
        repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")
        repoFavorito.marcarFavorito("ana@uji.es", "vehiculo", "1234ABC")
        repoFavorito.marcarFavorito("ana@uji.es", "ruta", "Ir a la playa")
    }

    // ---------- HU29-E01 (Válido: favorito desmarcado con éxito) ----------
    @Test
    fun HU29_E01() {
        runBlocking {
            // GIVEN: sesión activa, los elementos existen, están marcados como
            // favoritos y hay conexión a la BBDD
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            marcarFavoritosPrevios()

            // WHEN: el usuario desmarca un lugar, un vehículo y una ruta
            val lugarOk = servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana")
            val vehiculoOk = servicioFavorito.desmarcarFavorito("vehiculo", "1234ABC")
            val rutaOk = servicioFavorito.desmarcarFavorito("ruta", "Ir a la playa")

            // THEN: los tres desmarcados se confirman
            assertEquals(true, lugarOk)
            assertEquals(true, vehiculoOk)
            assertEquals(true, rutaOk)
            // Estado: la condición de favorito queda retirada (el elemento
            // sale del inicio de la lista)
            assertEquals(0, repoFavorito.favoritos.size)
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "vehiculo", "1234ABC"))
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "ruta", "Ir a la playa"))
        }
    }

    // ---------- HU29-E02 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU29_E02() {
        runBlocking {
            // GIVEN: el usuario tiene sesión activa y el elemento es favorito
            // pero se produce un error de conexión con la BBDD
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = false
            marcarFavoritosPrevios()

            // WHEN: se intenta desmarcar sin conexión
            // THEN: NO se desmarca → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: no hubo actualización solo local: la marca sigue en el
            // servidor (evita desincronización)
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(3, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E03 (Inválido: el elemento no es favorito) ----------
    @Test
    fun HU29_E03() {
        runBlocking {
            // GIVEN: el usuario con sesión activa intenta desmarcar un
            // elemento que ya no posee la marca de favorito
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true

            // WHEN: se solicita desmarcar un elemento sin la marca
            // THEN: NO se completa → NotFavoriteException
            assertThrows(NotFavoriteException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: inconsistencia informada sin alterar el repositorio
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU29_E04() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoFavorito.conexionDisponible = true
            marcarFavoritosPrevios()

            // WHEN: se intenta retirar la marca de favorito sin autenticar
            // THEN: NO se desmarca → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: ninguna preferencia modificada sin sesión
            assertEquals(3, repoFavorito.favoritos.size)
        }
    }
}
