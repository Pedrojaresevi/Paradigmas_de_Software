package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InactiveCredentialException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU03 (cierre de sesión del usuario).
 * Usan un doble en memoria (InMemoryAutRepo): se ejecutan de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio (sesión, credencial, conexión) y el THEN verifica que un error
 * no lo altera.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class CerrarSesionAT {

    private lateinit var repo: InMemoryAutRepo
    private lateinit var servicioAutenticacion: AutenticacionServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repo = InMemoryAutRepo()
        servicioAutenticacion = AutenticacionServicio(repo)
    }

    // ---------- HU03-E01 (Válido: cierre de sesión exitoso) ----------
    @Test
    fun HU03_E01() {
        runBlocking {
            // GIVEN: hay una sesión activa en el repositorio
            repo.sesionActiva = true

            // WHEN: se solicita cerrar la sesión
            val resultado = servicioAutenticacion.cerrarSesion()

            // THEN: la sesión se cierra correctamente y queda inactiva
            assertTrue(resultado)
            assertFalse(repo.sesionActiva)
        }
    }

    // ---------- HU03-E02 (Inválido: credencial no activa) ----------
    @Test
    fun HU03_E02() {
        // GIVEN: la sesión está activa pero la credencial NO lo está
        repo.sesionActiva = true
        repo.credencialActiva = false

        // WHEN: se solicita cerrar la sesión
        // THEN: la sesión NO se cierra → InactiveCredentialException
        assertThrows(InactiveCredentialException::class.java) {
            runBlocking { servicioAutenticacion.cerrarSesion() }
        }
        // THEN: la sesión sigue activa (el estado no se altera)
        assertTrue(repo.sesionActiva)
    }

    // ---------- HU03-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU03_E03() {
        // GIVEN: hay sesión activa pero el repositorio NO tiene conexión
        repo.sesionActiva = true
        repo.conexionDisponible = false

        // WHEN: se solicita cerrar la sesión
        // THEN: la sesión NO se cierra → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking { servicioAutenticacion.cerrarSesion() }
        }
        // THEN: la sesión sigue activa (el estado no se altera)
        assertTrue(repo.sesionActiva)
    }

    // ---------- HU03-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU03_E04() {
        // GIVEN: NO hay ninguna sesión activa en el repositorio
        repo.sesionActiva = false

        // WHEN: se solicita cerrar la sesión
        // THEN: la sesión NO se cierra → SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioAutenticacion.cerrarSesion() }
        }
        // THEN: la sesión sigue inactiva (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }
}
