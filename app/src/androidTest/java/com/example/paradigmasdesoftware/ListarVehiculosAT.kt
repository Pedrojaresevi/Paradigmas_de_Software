package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.VehiculoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU14 (consulta de la lista de vehículos).
 * Usan dobles en memoria (InMemoryVehiculoRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real del repositorio y el THEN verifica que un error no lo altera.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ListarVehiculosAT {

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
        emailUsuario = "ana@uji.es"
    )

    /** Vehículo de otra persona: el usuario actual no debe verlo. */
    private fun vehiculoAjeno() = Vehiculo(
        matricula = "9999ZZZ",
        marca = "Renault",
        modelo = "Clio",
        emailUsuario = "otra_persona@uji.es"
    )

    // ---------- HU14-E01 (Válido: con vehículos registrados) ----------
    @Test
    fun HU14_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, conexión y el usuario tiene
            // un vehículo registrado en el repositorio
            repoAuth.sesionActiva = true
            repoVehiculo.vehiculos["1234ABC"] = vehiculoDePrueba()
            // ...además hay vehículos de otras personas en la BBDD
            repoVehiculo.vehiculos["9999ZZZ"] = vehiculoAjeno()

            // WHEN: se solicita la lista de vehículos
            val lista = servicioVehiculo.listarVehiculos()

            // THEN: la lista se muestra con éxito y contiene SU vehículo
            assertNotNull(lista)
            assertEquals(1, lista.size)
            assertEquals("1234ABC", lista[0].matricula)
        }
    }

    // ---------- HU14-E02 (Válido: sin vehículos registrados) ----------
    @Test
    fun HU14_E02() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión pero el usuario NO tiene
            // vehículos registrados (los que hay son de otras personas)
            repoAuth.sesionActiva = true
            repoVehiculo.vehiculos["9999ZZZ"] = vehiculoAjeno()

            // WHEN: se solicita la lista de vehículos
            val lista = servicioVehiculo.listarVehiculos()

            // THEN: la lista se muestra con éxito (vacía, pero mostrada)
            assertNotNull(lista)
            assertTrue(lista.isEmpty())
        }
    }

    // ---------- HU14-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU14_E03() {
        // GIVEN: hay sesión activa y un vehículo registrado, pero el
        // repositorio NO tiene conexión
        repoAuth.sesionActiva = true
        repoVehiculo.vehiculos["1234ABC"] = vehiculoDePrueba()
        repoVehiculo.conexionDisponible = false

        // WHEN: se solicita la lista de vehículos
        // THEN: la lista NO se muestra → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioVehiculo.listarVehiculos() }
        }
        // THEN: el vehículo sigue almacenado (el estado no se altera)
        assertEquals(1, repoVehiculo.vehiculos.size)
    }
}
