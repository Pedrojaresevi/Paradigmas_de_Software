package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryCuentaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.CuentaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU04 (eliminación de cuenta de usuario).
 * Usan dobles en memoria (InMemoryCuentaRepo, InMemoryAutRepo e
 * InMemoryVehiculoRepo): se ejecutan de forma aislada de Firebase.
 */
@RunWith(AndroidJUnit4::class)
class EliminarCuentaAT {

    private lateinit var repoCuenta: InMemoryCuentaRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var repoVehiculo: InMemoryVehiculoRepo
    private lateinit var servicioCuenta: CuentaServicio

    @Before
    fun setUp() {
        repoCuenta = InMemoryCuentaRepo()
        repoAuth = InMemoryAutRepo()
        repoVehiculo = InMemoryVehiculoRepo()
        servicioCuenta = CuentaServicio(repoCuenta, repoAuth, repoVehiculo)
    }

    // ---------- HU04-E01 (Válido: Eliminación confirmada) ----------
    @Test
    fun HU04_E01() {
        runBlocking {
            // GIVEN: el usuario está registrado, hay sesión activa y tiene vehículo propio
            val email = "rayanD@gmail.com"
            repoCuenta.usuarios[email] = Usuario(email = email)
            repoAuth.usuarioEnSesion = Usuario(email = email)
            val confirmacion = true
            repoVehiculo.vehiculos["1234ABC"] = Vehiculo(
                matricula = "1234ABC",
                marca = "Seat",
                modelo = "León",
                emailUsuario = email
            )

            // GIVEN: otra persona tiene también su cuenta y vehículo
            val otroEmail = "pedroJ@gmail.com"
            repoCuenta.usuarios[otroEmail] = Usuario(email = otroEmail)
            repoVehiculo.vehiculos["5555XYZ"] = Vehiculo(
                matricula = "5555XYZ",
                marca = "Renault",
                modelo = "Clio",
                emailUsuario = otroEmail
            )

            // WHEN: se trata de borrar la cuenta
            val resultado = servicioCuenta.eliminarCuenta(email, confirmacion)

            // THEN: la cuenta se elimina junto con sus vehículos y se cierra la sesión
            assertTrue(resultado)
            assertFalse(repoCuenta.usuarios.containsKey(email))
            assertTrue(repoVehiculo.vehiculos.values.none { it.emailUsuario == email })
            assertFalse(repoAuth.sesionActiva)

            // THEN: los datos de otra persona permanecen intactos
            assertTrue(repoCuenta.usuarios.containsKey(otroEmail))
            assertTrue(repoVehiculo.vehiculos.containsKey("5555XYZ"))
        }
    }

    // ---------- HU04-E02 (Inválido: Confirmación rechazada) ----------
    @Test
    fun HU04_E02() {
        val email = "rayanD@gmail.com"
        runBlocking {
            repoCuenta.usuarios[email] = Usuario(email = email)
            repoAuth.usuarioEnSesion = Usuario(email = email)
        }

        assertThrows(OperationCancelledException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(email, false) }
        }
        assertTrue(repoCuenta.usuarios.containsKey(email))
    }

    // ---------- HU04-E03 (Inválido: Sin sesión activa) ----------
    @Test
    fun HU04_E03() {
        val email = "rayanD@gmail.com"
        runBlocking {
            repoCuenta.usuarios[email] = Usuario(email = email)
            repoAuth.sesionActiva = false
        }

        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(email, true) }
        }
        assertTrue(repoCuenta.usuarios.containsKey(email))
    }

    // ---------- HU04-E04 (Inválido: la cuenta es de otra persona) ----------
    @Test
    fun HU04_E04() {
        val emailAna = "ana@uji.es"
        val emailPedro = "pedro@uji.es"
        runBlocking {
            repoCuenta.usuarios[emailAna] = Usuario(email = emailAna)
            repoCuenta.usuarios[emailPedro] = Usuario(email = emailPedro)
            repoAuth.usuarioEnSesion = Usuario(email = emailAna)
        }

        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(emailPedro, true) }
        }
        assertTrue(repoCuenta.usuarios.containsKey(emailAna))
        assertTrue(repoCuenta.usuarios.containsKey(emailPedro))
    }
}