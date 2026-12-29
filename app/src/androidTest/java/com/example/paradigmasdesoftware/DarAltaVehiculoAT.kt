package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidVehicleDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.VehiculoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU13 (alta de un vehículo).
 * Usan dobles en memoria (InMemoryVehiculoRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (sesión, conexión, vehículos) y el THEN verifica que un error no altera
 * el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class DarAltaVehiculoAT {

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
        modelo = "León",
        // se da de alta en SU cuenta (la sesión es de ana@uji.es)
        emailUsuario = "ana@uji.es"
    )

    private fun vehiculoInvalido() = Vehiculo(
        matricula = "",
        marca = "",
        modelo = "",
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU13-E01 (Válido: alta exitosa) ----------
    @Test
    fun HU13_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, datos del vehículo válidos y conexión
            repoAuth.sesionActiva = true

            // WHEN: se solicita dar de alta el vehículo
            val resultado = servicioVehiculo.darAltaVehiculo(vehiculoDePrueba())

            // THEN: el vehículo se da de alta correctamente y queda almacenado
            assertTrue(resultado)
            assertTrue(repoVehiculo.vehiculos.containsKey("1234ABC"))
        }
    }

    // ---------- HU13-E02 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU13_E02() {
        // GIVEN: hay sesión activa y datos válidos pero NO hay conexión
        repoAuth.sesionActiva = true
        repoVehiculo.conexionDisponible = false

        // WHEN: se solicita dar de alta el vehículo
        // THEN: el vehículo NO se da de alta → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioVehiculo.darAltaVehiculo(vehiculoDePrueba()) }
        }
        // THEN: no se almacenó ningún vehículo (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.isEmpty())
    }

    // ---------- HU13-E03 (Inválido: datos del vehículo no válidos) ----------
    @Test
    fun HU13_E03() {
        // GIVEN: hay sesión activa pero los atributos del vehículo NO son
        // válidos (matrícula, marca y modelo vacíos)
        repoAuth.sesionActiva = true

        // WHEN: se solicita dar de alta el vehículo
        // THEN: el vehículo NO se da de alta → InvalidVehicleDataException
        assertThrows(InvalidVehicleDataException::class.java) {
            runBlocking { servicioVehiculo.darAltaVehiculo(vehiculoInvalido()) }
        }
        // THEN: no se almacenó ningún vehículo (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.isEmpty())
    }

    // ---------- HU13-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU13_E04() {
        // GIVEN: NO hay sesión activa en el repositorio
        repoAuth.sesionActiva = false

        // WHEN: se solicita dar de alta el vehículo
        // THEN: el vehículo NO se da de alta → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioVehiculo.darAltaVehiculo(vehiculoDePrueba()) }
        }
        // THEN: no se almacenó ningún vehículo (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.isEmpty())
    }

    // ---------- HU13-E05 (Inválido: el vehículo es de otra cuenta) ----------
    @Test
    fun HU13_E05() {
        // GIVEN: hay sesión activa (ana@uji.es) y datos válidos, pero el
        // vehículo se envía A NOMBRE DE OTRA PERSONA
        repoAuth.sesionActiva = true

        // WHEN: se solicita dar de alta el vehículo de otra persona
        // THEN: el vehículo NO se da de alta → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking {
                servicioVehiculo.darAltaVehiculo(
                    vehiculoDePrueba().copy(emailUsuario = "pedroJ@gmail.com")
                )
            }
        }
        // THEN: no se almacenó ningún vehículo (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.isEmpty())
    }
}
