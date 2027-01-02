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
 * InMemoryVehiculoRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (cuenta registrada, sesión,
 * datos propios y ajenos) y el THEN verifica que un error no altera el estado
 * del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EliminarCuentaAT {

    private lateinit var repoCuenta: InMemoryCuentaRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var repoVehiculo: InMemoryVehiculoRepo
    private lateinit var servicioCuenta: CuentaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoCuenta = InMemoryCuentaRepo()
        repoAuth = InMemoryAutRepo()
        repoVehiculo = InMemoryVehiculoRepo()
        servicioCuenta = CuentaServicio(repoCuenta, repoAuth, repoVehiculo)
    }

    // ---------- HU04-E01 (Válido: Eliminación confirmada) ----------
    @Test
    fun HU04_E01() {
        runBlocking {
            // GIVEN: el usuario está registrado y hay sesión activa;
            // acepta la confirmación del aviso de eliminación y tiene datos
            // propios en la aplicación (su vehículo)
            val email = "rayanD@gmail.com"
            repoCuenta.usuarios[email] = Usuario(email = email)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = email)
            val confirmacion = true
            repoVehiculo.vehiculos["1234ABC"] = Vehiculo(
                matricula = "1234ABC",
                marca = "Seat",
                modelo = "León",
                emailUsuario = email
            )

            // GIVEN: y OTRA PERSONA tiene también sus datos en la aplicación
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

            // THEN: la cuenta se elimina correctamente
            assertTrue(resultado)
            assertFalse(repoCuenta.usuarios.containsKey(email))
            // THEN: JUNTO CON TODOS SUS DATOS ASOCIADOS no queda nada SUYO
            assertTrue(repoVehiculo.vehiculos.values.none { it.emailUsuario == email })
            // THEN: y se CIERRA LA SESIÓN ACTIVA (HU04-E01 Then del PDF:
            // "junto con todos sus datos asociados, cierra la sesión activa")
            assertFalse(repoAuth.sesionActiva)
            // THEN: los datos de OTRA PERSONA permanecen intactos (una
            // implementación que borrara todo lo que hay en la BBDD no sirve)
            assertTrue(repoCuenta.usuarios.containsKey(otroEmail))
            assertTrue(repoVehiculo.vehiculos.containsKey("5555XYZ"))
        }
    }

    // ---------- HU04-E02 (Inválido: Confirmación rechazada) ----------
    @Test
    fun HU04_E02() {
        // GIVEN: el usuario está registrado y con sesión activa, pero
        // rechaza o no acepta la confirmación de borrado
        val email = "rayanD@gmail.com"
        runBlocking {
            repoCuenta.usuarios[email] = Usuario(email = email)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = email)
        }

        // WHEN: se intenta eliminar la cuenta sin confirmación
        // THEN: Lanza OperationCancelledException
        assertThrows(OperationCancelledException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(email, false) }
        }
        // THEN: la cuenta sigue existiendo (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(email))
    }

    // ---------- HU04-E03 (Inválido: Sin sesión activa) ----------
    @Test
    fun HU04_E03() {
        // GIVEN: el usuario consta en el repositorio pero NO hay sesión activa
        val email = "rayanD@gmail.com"
        runBlocking {
            repoCuenta.usuarios[email] = Usuario(email = email)
            repoAuth.sesionActiva = false
        }

        // WHEN: se intenta eliminar la cuenta
        // THEN: Lanza SessionNotActiveException (protege los datos)
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(email, true) }
        }
        // THEN: la cuenta sigue existiendo (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(email))
    }

    // ---------- HU04-E04 (Inválido: la cuenta es de otra persona) ----------
    @Test
    fun HU04_E04() {
        // GIVEN: ana está registrada y logueada, pero se intenta borrar la
        // cuenta de OTRA persona (pedro)
        val emailAna = "ana@uji.es"
        val emailPedro = "pedro@uji.es"
        runBlocking {
            repoCuenta.usuarios[emailAna] = Usuario(email = emailAna)
            repoCuenta.usuarios[emailPedro] = Usuario(email = emailPedro)
            repoAuth.usuarioEnSesion = Usuario(email = emailAna)
        }

        // WHEN: se intenta eliminar la cuenta de PEDRO estando logueada como ANA
        // THEN: NO se borra: nadie puede eliminar una cuenta ajena → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(emailPedro, true) }
        }
        // THEN: la cuenta ajena sigue intacta (nadie la alteró)
        assertTrue(repoCuenta.usuarios.containsKey(emailAna))
        assertTrue(repoCuenta.usuarios.containsKey(emailPedro))
    }
}
