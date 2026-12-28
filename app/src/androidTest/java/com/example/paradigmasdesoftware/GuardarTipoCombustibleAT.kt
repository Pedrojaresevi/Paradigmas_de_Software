package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidFuelTypeException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.VehicleNotFoundException
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.VehiculoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU17 (selección del tipo de combustible o
 * energía que utiliza el vehículo: gasolina, diésel, eléctrico...).
 * Usan dobles en memoria (InMemoryVehiculoRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (conexión, vehículo registrado y tipo de combustible elegido) y el THEN
 * verifica que la preferencia queda asociada al vehículo o que un error no la
 * persiste.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU17.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class GuardarTipoCombustibleAT {

    private lateinit var repoVehiculo: InMemoryVehiculoRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioVehiculo: VehiculoServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoVehiculo = InMemoryVehiculoRepo()
        repoAuth = InMemoryAutRepo()
        servicioVehiculo = VehiculoServicio(
            repoVehiculo,
            repoAuth,
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun vehiculoDePrueba() = Vehiculo(
        matricula = "1234ABC",
        marca = "Seat",
        modelo = "León"
    )

    // ---------- HU17-E01 (Válido: selección guardada con éxito) ----------
    @Test
    fun HU17_E01() {
        runBlocking {
            // GIVEN: hay conexión, el vehículo existe y el usuario selecciona
            // un tipo de combustible soportado (gasolina)
            repoVehiculo.conexionDisponible = true
            repoVehiculo.darAltaVehiculo(vehiculoDePrueba())

            // WHEN: se guarda la preferencia de combustible del vehículo
            val guardado = servicioVehiculo.guardarTipoCombustible(
                vehiculo = vehiculoDePrueba(),
                tipoCombustible = "gasolina"
            )

            // THEN: la preferencia se asocia correctamente al vehículo
            assertTrue(guardado)
            assertEquals("gasolina", repoVehiculo.combustibles["1234ABC"])
        }
    }

    // ---------- HU17-E02 (Inválido: tipo de combustible no soportado) ----------
    @Test
    fun HU17_E02() {
        runBlocking {
            // GIVEN: hay conexión y el vehículo es válido pero el usuario no
            // selecciona ningún combustible (opción vacía)
            repoVehiculo.conexionDisponible = true
            repoVehiculo.darAltaVehiculo(vehiculoDePrueba())

            // WHEN: se intenta guardar la preferencia sin elegir combustible
            // THEN: NO se guarda → InvalidFuelTypeException
            assertThrows(InvalidFuelTypeException::class.java) {
                runBlocking {
                    servicioVehiculo.guardarTipoCombustible(
                        vehiculo = vehiculoDePrueba(),
                        tipoCombustible = ""
                    )
                }
            }
            // THEN: el repositorio queda sin la preferencia inválida
            assertTrue(repoVehiculo.combustibles.isEmpty())
        }
    }

    // ---------- HU17-E03 (Inválido: vehículo no registrado) ----------
    @Test
    fun HU17_E03() {
        runBlocking {
            // GIVEN: hay conexión pero NO hay ningún vehículo registrado al
            // que asociar el combustible
            repoVehiculo.conexionDisponible = true

            // WHEN: se intenta guardar la preferencia de un vehículo inexistente
            // THEN: NO se guarda → VehicleNotFoundException
            assertThrows(VehicleNotFoundException::class.java) {
                runBlocking {
                    servicioVehiculo.guardarTipoCombustible(
                        vehiculo = vehiculoDePrueba(),
                        tipoCombustible = "gasolina"
                    )
                }
            }
            // THEN: no se asocia combustible a ningún vehículo
            assertTrue(repoVehiculo.combustibles.isEmpty())
        }
    }

    // ---------- HU17-E04 (Inválido: sin conexión a la BBDD/API) ----------
    @Test
    fun HU17_E04() {
        runBlocking {
            // GIVEN: el vehículo y el combustible son válidos pero falla la
            // conexión con la base de datos
            repoVehiculo.conexionDisponible = false
            repoVehiculo.darAltaVehiculo(vehiculoDePrueba())

            // WHEN: se intenta guardar la preferencia
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioVehiculo.guardarTipoCombustible(
                        vehiculo = vehiculoDePrueba(),
                        tipoCombustible = "gasolina"
                    )
                }
            }
            // THEN: la conexión sigue caída y no se persistió nada
            assertFalse(repoVehiculo.hayConexion())
            assertTrue(repoVehiculo.combustibles.isEmpty())
        }
    }
}
