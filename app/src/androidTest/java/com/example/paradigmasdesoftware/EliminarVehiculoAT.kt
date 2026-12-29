package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.VehiculoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU15 (eliminación de un vehículo).
 * Usan dobles en memoria (InMemoryVehiculoRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (sesión, conexión, vehículo almacenado) y el THEN verifica que un error
 * no altera el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EliminarVehiculoAT {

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
        // pertenece al usuario de la sesión (ana@uji.es)
        emailUsuario = "ana@uji.es"
    )

    /** Vehículo de otra persona: la sesión actual no debe poder borrarlo. */
    private fun vehiculoAjeno() = Vehiculo(
        matricula = "9999ZZZ",
        marca = "Renault",
        modelo = "Clio",
        emailUsuario = "pedroJ@gmail.com"
    )

    // ---------- HU15-E01 (Válido: eliminación exitosa) ----------
    @Test
    fun HU15_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y el vehículo está dado de alta
            repoAuth.sesionActiva = true
            repoVehiculo.vehiculos["1234ABC"] = vehiculoDePrueba()

            // WHEN: se solicita eliminar el vehículo
            val resultado = servicioVehiculo.eliminarVehiculo(vehiculoDePrueba())

            // THEN: el vehículo se elimina correctamente y ya no está almacenado
            assertTrue(resultado)
            assertTrue(repoVehiculo.vehiculos.isEmpty())
        }
    }

    // ---------- HU15-E02 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU15_E02() {
        // GIVEN: hay sesión activa y el vehículo dado de alta, pero NO hay conexión
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["1234ABC"] = vehiculoDePrueba()
        repoVehiculo.conexionDisponible = false

        // WHEN: se solicita eliminar el vehículo
        // THEN: el vehículo NO se elimina → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioVehiculo.eliminarVehiculo(vehiculoDePrueba()) }
        }
        // THEN: el vehículo sigue almacenado (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.containsKey("1234ABC"))
    }

    // ---------- HU15-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU15_E03() {
        // GIVEN: NO hay sesión activa, pero el vehículo está dado de alta
        repoAuth.sesionActiva = false
        repoVehiculo.vehiculos["1234ABC"] = vehiculoDePrueba()

        // WHEN: se solicita eliminar el vehículo
        // THEN: el vehículo NO se elimina → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioVehiculo.eliminarVehiculo(vehiculoDePrueba()) }
        }
        // THEN: el vehículo sigue almacenado (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.containsKey("1234ABC"))
    }

    // ---------- HU15-E04 (Inválido: el vehículo es de otra persona) ----------
    @Test
    fun HU15_E04() {
        // GIVEN: hay sesión activa (ana@uji.es) y conexión, pero el vehículo
        // que se pide borrar pertenece a OTRA PERSONA (pedroJ@gmail.com)
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["9999ZZZ"] = vehiculoAjeno()

        // WHEN: se solicita eliminar el vehículo ajeno
        // THEN: el vehículo NO se elimina → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioVehiculo.eliminarVehiculo(vehiculoAjeno()) }
        }
        // THEN: el vehículo ajeno sigue almacenado (el estado no se altera)
        assertTrue(repoVehiculo.vehiculos.containsKey("9999ZZZ"))
        assertEquals(
            "pedroJ@gmail.com",
            repoVehiculo.vehiculos["9999ZZZ"]?.emailUsuario
        )
    }
}
