package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidVehicleDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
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
 * Pruebas de aceptación de la HU16 (modificación de los datos de un vehículo).
 * Usan dobles en memoria (InMemoryVehiculoRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (sesión, conexión, vehículo almacenado) y el THEN verifica que un error
 * no altera el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ModificarVehiculoAT {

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

    private fun vehiculoOriginal() = Vehiculo(
        matricula = "1234ABC",
        marca = "Renault",
        modelo = "Clio",
        // pertenece al usuario de la sesión (ana@uji.es)
        emailUsuario = "ana@uji.es"
    )

    private fun vehiculoDePrueba() = Vehiculo(
        matricula = "1234ABC",
        marca = "Seat",
        modelo = "León",
        emailUsuario = "ana@uji.es"
    )

    private fun vehiculoInvalido() = Vehiculo(
        matricula = "",
        marca = "",
        modelo = "",
        emailUsuario = "ana@uji.es"
    )

    /** Vehículo de otra persona: la sesión actual no debe poder modificarlo. */
    private fun vehiculoAjeno() = Vehiculo(
        matricula = "9999ZZZ",
        marca = "Renault",
        modelo = "Clio",
        emailUsuario = "pedroJ@gmail.com"
    )

    /** Cambios sobre el vehículo ajeno: su dueño jamás los vería aplicados. */
    private fun vehiculoAjenoModificado() = Vehiculo(
        matricula = "9999ZZZ",
        marca = "Seat",
        modelo = "León",
        emailUsuario = "pedroJ@gmail.com"
    )

    // ---------- HU16-E01 (Válido: actualización exitosa) ----------
    @Test
    fun HU16_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, el vehículo está dado de alta, hay
            // conexión y los nuevos datos del vehículo son válidos
            repoAuth.sesionActiva = true
            repoVehiculo.vehiculos["1234ABC"] = vehiculoOriginal()

            // WHEN: se solicita modificar el vehículo
            val resultado = servicioVehiculo.modificarVehiculo(vehiculoDePrueba())

            // THEN: el vehículo se actualiza correctamente con los nuevos datos
            assertTrue(resultado)
            assertEquals("Seat", repoVehiculo.vehiculos["1234ABC"]?.marca)
            assertEquals("León", repoVehiculo.vehiculos["1234ABC"]?.modelo)
        }
    }

    // ---------- HU16-E02 (Inválido: nuevos datos no válidos) ----------
    @Test
    fun HU16_E02() {
        // GIVEN: hay sesión activa, conexión y el vehículo dado de alta, pero
        // los NUEVOS datos NO son válidos (matrícula, marca y modelo vacíos)
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["1234ABC"] = vehiculoOriginal()

        // WHEN: se solicita modificar el vehículo
        // THEN: el vehículo NO se actualiza → InvalidVehicleDataException
        assertThrows(InvalidVehicleDataException::class.java) {
            runBlocking { servicioVehiculo.modificarVehiculo(vehiculoInvalido()) }
        }
        // THEN: el vehículo conserva sus datos originales (el estado no se
        // altera y no se creó ninguna entrada inválida)
        assertEquals("Renault", repoVehiculo.vehiculos["1234ABC"]?.marca)
        assertFalse(repoVehiculo.vehiculos.containsKey(""))
    }

    // ---------- HU16-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU16_E03() {
        // GIVEN: hay sesión activa y el vehículo dado de alta, pero NO hay conexión
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["1234ABC"] = vehiculoOriginal()
        repoVehiculo.conexionDisponible = false

        // WHEN: se solicita modificar el vehículo
        // THEN: el vehículo NO se actualiza → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioVehiculo.modificarVehiculo(vehiculoDePrueba()) }
        }
        // THEN: el vehículo conserva sus datos originales (el estado no se altera)
        assertEquals("Renault", repoVehiculo.vehiculos["1234ABC"]?.marca)
    }

    // ---------- HU16-E04 (Inválido: el vehículo es de otra persona) ----------
    @Test
    fun HU16_E04() {
        // GIVEN: hay sesión activa (ana@uji.es) y conexión, pero el vehículo
        // que se pide modificar pertenece a OTRA PERSONA (pedroJ@gmail.com)
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["9999ZZZ"] = vehiculoAjeno()

        // WHEN: se solicita modificar el vehículo ajeno
        // THEN: el vehículo NO se actualiza → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioVehiculo.modificarVehiculo(vehiculoAjenoModificado()) }
        }
        // THEN: el vehículo ajeno conserva sus datos originales (nadie lo alteró)
        assertEquals("Renault", repoVehiculo.vehiculos["9999ZZZ"]?.marca)
        assertEquals(
            "pedroJ@gmail.com",
            repoVehiculo.vehiculos["9999ZZZ"]?.emailUsuario
        )
    }
}
