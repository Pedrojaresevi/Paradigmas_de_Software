package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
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
 * Pruebas de aceptación de la HU26 (marcar como favorito cada elemento de la
 * aplicación: lugares de interés, vehículos y rutas, para que aparezcan los
 * primeros cuando se listan). Usan dobles en memoria (InMemoryFavoritoRepo e
 * InMemoryAutRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (sesión, conexión y el
 * elemento existente en la BBDD) y el THEN verifica que el elemento queda
 * marcado como favorito o que un error impide guardar la preferencia.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class MarcarFavoritoAT {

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

    // ---------- HU26-E01 (Válido: elemento marcado como favorito) ----------
    @Test
    fun HU26_E01() {
        runBlocking {
            // GIVEN: sesión activa, los elementos existen en la BBDD y la
            // conexión funciona correctamente
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true

            // WHEN: el usuario marca como favorito un lugar, un vehículo y una ruta
            val lugarOk = servicioFavorito.marcarFavorito("lugar", "Playa de Burriana")
            val vehiculoOk = servicioFavorito.marcarFavorito("vehiculo", "1234ABC")
            val rutaOk = servicioFavorito.marcarFavorito("ruta", "Ir a la playa")

            // THEN: los tres marcados se confirman
            assertEquals(true, lugarOk)
            assertEquals(true, vehiculoOk)
            assertEquals(true, rutaOk)
            // Estado: los tres quedan registrados como favoritos para ser
            // posicionados al inicio de los listados
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "vehiculo", "1234ABC"))
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "ruta", "Ir a la playa"))
        }
    }

    // ---------- HU26-E02 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU26_E02() {
        runBlocking {
            // GIVEN: el elemento existe y la sesión está activa pero no se
            // logra conectar con la base de datos
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = false

            // WHEN: se intenta marcar el elemento como favorito sin conexión
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: la preferencia no se actualizó en el servidor
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU26-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU26_E03() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoFavorito.conexionDisponible = true

            // WHEN: se intenta ejecutar la acción de marcar como favorito
            // THEN: NO se guarda → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: ningún elemento queda marcado sin autenticar
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }
}
