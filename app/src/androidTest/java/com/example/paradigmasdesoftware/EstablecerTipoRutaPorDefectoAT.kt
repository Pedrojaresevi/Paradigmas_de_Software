package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidRouteDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU28 (establecer un tipo de ruta — más
 * rápida, más corta o más económica — por defecto en el cálculo de rutas).
 * Usa un doble en memoria (InMemoryRutaRepo): se ejecuta de forma aislada de
 * Firebase (patrón Repository). El GIVEN prepara el estado real (conexión y
 * selección del criterio) y el THEN verifica que la preferencia queda
 * guardada y consultable o que un error no la persiste.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU28.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EstablecerTipoRutaPorDefectoAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repoRuta = InMemoryRutaRepo()
        servicioRuta = RutaServicio(repoRuta)
    }

    // ---------- HU28-E01 (Válido: preferencia guardada con éxito) ----------
    @Test
    fun HU28_E01() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD y el usuario selecciona un
            // criterio de ruta válido (los tres tipos soportados)
            repoRuta.conexionDisponible = true

            // WHEN: se guarda la preferencia de tipo de ruta por defecto
            val rapida = servicioRuta.establecerTipoRutaPorDefecto("rapida")
            val corta = servicioRuta.establecerTipoRutaPorDefecto("corta")
            val economica = servicioRuta.establecerTipoRutaPorDefecto("economica")

            // THEN: los tres registros se confirman
            assertEquals(true, rapida)
            assertEquals(true, corta)
            assertEquals(true, economica)
            // Estado: la última preferencia queda registrada para ser aplicada
            // por defecto en nuevas búsquedas
            assertEquals("economica", repoRuta.tipoRutaPorDefecto)
            assertEquals("economica", servicioRuta.obtenerTipoRutaPorDefecto())
        }
    }

    // ---------- HU28-E02 (Inválido: tipo de ruta no soportado) ----------
    @Test
    fun HU28_E02() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD pero el tipo de ruta seleccionado
            // no cumple las opciones válidas del sistema
            repoRuta.conexionDisponible = true

            // WHEN: se intenta guardar un criterio no contemplado
            // THEN: NO se guarda → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking { servicioRuta.establecerTipoRutaPorDefecto("teleportacion") }
            }
            // Estado: no se guardó ninguna configuración de enrutamiento inválida
            assertNull(repoRuta.tipoRutaPorDefecto)
        }
    }

    // ---------- HU28-E03 (Inválido: fallo de conexión con la BBDD) ----------
    @Test
    fun HU28_E03() {
        runBlocking {
            // GIVEN: el tipo de ruta es válido pero se produce un fallo de
            // conexión con la base de datos
            repoRuta.conexionDisponible = false

            // WHEN: se intenta guardar la preferencia sin conexión
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.establecerTipoRutaPorDefecto("rapida") }
            }
            // Estado: la preferencia no se persistió (integridad de los ajustes)
            assertNull(repoRuta.tipoRutaPorDefecto)
        }
    }
}
