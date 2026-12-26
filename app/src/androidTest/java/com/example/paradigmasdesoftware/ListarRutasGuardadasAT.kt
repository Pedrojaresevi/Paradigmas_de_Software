package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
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
 * Pruebas de aceptación de la HU23 (consultar el listado de rutas guardadas
 * en el perfil del usuario). Usan dobles en memoria (InMemoryRutaRepo): se
 * ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN prepara
 * el estado real (conexión y rutas guardadas previamente) y el THEN verifica
 * la lista devuelta o que un error impide recuperar el historial.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU23.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ListarRutasGuardadasAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(repoRuta)
    }

    private fun ruta() = Ruta(
        origen = "Playa de Burriana",
        destino = "Castillo de Sagunto",
        metodoMovilidad = "coche",
        distanciaKm = 12.4,
        duracionMinutos = 18.0
    )

    /** Prepara el historial real del usuario en el repositorio. */
    private suspend fun guardar(nombre: String) {
        repoRuta.guardarRuta(RutaGuardada(nombre = nombre, ruta = ruta()))
    }

    // ---------- HU23-E01 (Válido: listado completo recuperado) ----------
    @Test
    fun HU23_E01() {
        runBlocking {
            // GIVEN: hay conexión con la BBDD y el usuario dispone de rutas
            // almacenadas previamente en su perfil
            repoRuta.conexionDisponible = true
            guardar("Ir a la playa")
            guardar("Visitar el castillo")

            // WHEN: se solicita el listado de rutas guardadas
            val lista = servicioRuta.listarRutasGuardadas()

            // THEN: se recupera la lista completa con sus detalles
            assertEquals(2, lista.size)
            assertEquals("Ir a la playa", lista[0].nombre)
            assertEquals("Visitar el castillo", lista[1].nombre)
            assertEquals("Playa de Burriana", lista[0].ruta.origen)
            assertEquals("Castillo de Sagunto", lista[0].ruta.destino)
            assertEquals(12.4, lista[0].ruta.distanciaKm, 0.0001)
        }
    }

    // ---------- HU23-E02 (Válido: historial vacío sin errores) ----------
    @Test
    fun HU23_E02() {
        runBlocking {
            // GIVEN: hay conexión con la BBDD pero el usuario no tiene
            // ninguna ruta guardada aún en su historial
            repoRuta.conexionDisponible = true

            // WHEN: se solicita el listado de rutas guardadas
            val lista = servicioRuta.listarRutasGuardadas()

            // THEN: colección vacía manejada sin errores
            assertTrue(lista.isEmpty())
        }
    }

    // ---------- HU23-E03 (Inválido: fallo de conexión con la BBDD) ----------
    @Test
    fun HU23_E03() {
        runBlocking {
            // GIVEN: hay rutas almacenadas pero se produce un fallo de
            // conexión con la BBDD o servicio
            repoRuta.conexionDisponible = true
            guardar("Ir a la playa")
            repoRuta.conexionDisponible = false

            // WHEN: se solicita el listado de rutas guardadas
            // THEN: NO se recupera → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.listarRutasGuardadas() }
            }
            // Estado: el historial almacenado queda intacto
            assertEquals(1, repoRuta.rutasGuardadas.size)
        }
    }
}
