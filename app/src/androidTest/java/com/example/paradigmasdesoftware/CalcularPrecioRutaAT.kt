package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidFuelTypeException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU17 (cálculo del precio de la ruta
 * según el tipo de combustible empleado).
 * Usa un doble en memoria (InMemoryRutaRepo): se ejecuta de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio y el THEN verifica que un error no lo altera.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class CalcularPrecioRutaAT {

    private lateinit var repo: InMemoryRutaRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repo = InMemoryRutaRepo()
        servicioRuta = RutaServicio(repo)
    }

    // ---------- HU17-E01 (Válido: cálculo de precio exitoso) ----------
    @Test
    fun HU17_E01() {
        runBlocking {
            // GIVEN: hay conexión, tipo de combustible válido y una ruta
            // con distancia disponible
            val tipoCombustible = "gasolina"
            val distanciaKm = 100.0

            // WHEN: se solicita el cálculo del precio de la ruta
            val precio = servicioRuta.calcularPrecioRuta(tipoCombustible, distanciaKm)

            // THEN: el precio se calcula con éxito
            assertTrue(precio >= 0.0)
        }
    }

    // ---------- HU17-E02 (Inválido: tipo de combustible no válido) ----------
    @Test
    fun HU17_E02() {
        // GIVEN: hay conexión pero el tipo de combustible NO es válido
        val tipoCombustible = "combustible_inexistente"
        val distanciaKm = 100.0

        // WHEN: se solicita el cálculo del precio de la ruta
        // THEN: NO se calcula → InvalidFuelTypeException
        assertThrows(InvalidFuelTypeException::class.java) {
            runBlocking { servicioRuta.calcularPrecioRuta(tipoCombustible, distanciaKm) }
        }
        // THEN: el repositorio sigue operativo (el error no lo altera)
        runBlocking { assertTrue(repo.hayConexion()) }
    }

    // ---------- HU17-E03 (Inválido: ruta/distancia no disponible) ----------
    @Test
    fun HU17_E03() {
        // GIVEN: hay conexión y combustible válido pero la ruta NO tiene
        // distancia disponible (0 km)
        val tipoCombustible = "gasolina"
        val distanciaKm = 0.0

        // WHEN: se solicita el cálculo del precio de la ruta
        // THEN: NO se calcula → RouteNotAvailableException
        assertThrows(RouteNotAvailableException::class.java) {
            runBlocking { servicioRuta.calcularPrecioRuta(tipoCombustible, distanciaKm) }
        }
        // THEN: el repositorio sigue operativo (el error no lo altera)
        runBlocking { assertTrue(repo.hayConexion()) }
    }

    // ---------- HU17-E04 (Inválido: sin conexión a la BBDD/API) ----------
    @Test
    fun HU17_E04() {
        // GIVEN: el repositorio NO tiene conexión a la BBDD/API
        repo.conexionDisponible = false
        val tipoCombustible = "gasolina"
        val distanciaKm = 100.0

        // WHEN: se solicita el cálculo del precio de la ruta
        // THEN: NO se calcula → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioRuta.calcularPrecioRuta(tipoCombustible, distanciaKm) }
        }
        // THEN: la conexión sigue caída (el error no la altera)
        runBlocking { assertFalse(repo.hayConexion()) }
    }
}
