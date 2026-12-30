package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU24 (eliminar una ruta guardada del historial
 * del usuario). Usan dobles en memoria (InMemoryAutRepo e InMemoryRutaRepo):
 * se ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN
 * prepara el estado real (sesión, conexión y rutas guardadas) y el THEN
 * verifica que la ruta seleccionada desaparece del listado o que un error
 * impide el borrado sin tocar el repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EliminarRutaAT {

    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoAut = InMemoryAutRepo()
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            lugarInteresRepo = InMemoryLugarInteresRepo(),
            enrutamientoRepo = InMemoryEnrutamientoRepo(),
            autenticacionRepo = repoAut,
            precioCombustibleRepo = InMemoryPrecioCombustibleRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun ruta() = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = 12.4,
        duracionMinutos = 18.0
    )

    /** Prepara el historial real de Ana en el repositorio (ella tiene sesión). */
    private suspend fun guardarHistorial() {
        repoRuta.guardarRuta(
            RutaGuardada(nombre = "Ir a la playa", ruta = ruta(), emailUsuario = "ana@uji.es")
        )
        repoRuta.guardarRuta(
            RutaGuardada(nombre = "Visitar el castillo", ruta = ruta(), emailUsuario = "ana@uji.es")
        )
    }

    // ---------- HU24-E01 (Válido: ruta eliminada con éxito) ----------
    @Test
    fun HU24_E01() {
        runBlocking {
            // GIVEN: sesión activa, la ruta existe en el historial y la BBDD
            // está disponible
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true
            guardarHistorial()

            // WHEN: el usuario elimina una ruta de su historial
            val eliminada = servicioRuta.eliminarRuta(nombre = "Ir a la playa")

            // THEN: el borrado se confirma y la ruta desaparece del listado
            assertEquals(true, eliminada)
            assertEquals(1, repoRuta.rutasGuardadas.size)
            assertEquals("Visitar el castillo", repoRuta.rutasGuardadas[0].nombre)
        }
    }

    // ---------- HU24-E02 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU24_E02() {
        runBlocking {
            // GIVEN: sesión activa y ruta existente pero no hay conexión
            // con la base de datos
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = false
            guardarHistorial()

            // WHEN: se intenta borrar la ruta sin conexión
            // THEN: NO se elimina → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.eliminarRuta(nombre = "Ir a la playa") }
            }
            // Estado: la ruta sigue en el listado (no se eliminó en el
            // cliente sin completar la transacción en el servidor)
            assertEquals(2, repoRuta.rutasGuardadas.size)
        }
    }

    // ---------- HU24-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU24_E03() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoRuta.conexionDisponible = true
            guardarHistorial()

            // WHEN: se solicita el borrado de una ruta guardada
            // THEN: NO se elimina → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioRuta.eliminarRuta(nombre = "Ir a la playa") }
            }
            // Estado: el historial queda intacto
            assertEquals(2, repoRuta.rutasGuardadas.size)
        }
    }

    // ---------- HU24-E04 (Inválido: la ruta es de otra persona) ----------
    @Test
    fun HU24_E04() {
        runBlocking {
            // GIVEN: sesión activa (ana@uji.es) y conexión, y en el
            // historial hay una ruta con ese nombre PERO ES DE OTRA PERSONA
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true
            repoRuta.guardarRuta(
                RutaGuardada(nombre = "Ir a la playa", ruta = ruta(), emailUsuario = "pedro@uji.es")
            )

            // WHEN: ana intenta eliminar "Ir a la playa", que no es suya
            // THEN: NO se elimina → NotAccountOwnerException (un false
            // silencioso no distinguiría de "no existe")
            assertThrows(NotAccountOwnerException::class.java) {
                runBlocking { servicioRuta.eliminarRuta(nombre = "Ir a la playa") }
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
