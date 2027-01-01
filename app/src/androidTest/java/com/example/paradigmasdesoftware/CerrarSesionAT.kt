package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InactiveCredentialException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU03 (cierre de sesión).
 * Usan un doble en memoria (InMemoryAutRepo): se ejecutan de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio y el THEN verifica que un error no lo altera.
 */
@RunWith(AndroidJUnit4::class)
class CerrarSesionAT {

    private lateinit var repo: InMemoryAutRepo
    private lateinit var servicioAutenticacion: AutenticacionServicio

    @Before
    fun setUp() {
        repo = InMemoryAutRepo()
        servicioAutenticacion = AutenticacionServicio(repo)
    }

    // ---------- HU03-E01 (Válido: sesión activa, conexión y credencial válida) ----------
    @Test
    fun HU03_E01() {
        runBlocking {
            // GIVEN: el usuario tiene sesión y credencial activa y hay conexión a la BBDD
            repo.usuarioEnSesion = Usuario(email = "pedroJ@gmail.com")
            repo.conexionDisponible = true
            repo.credencialActiva = true

            // WHEN: el usuario trata de cerrar sesión
            servicioAutenticacion.cerrarSesion()

            // THEN: la sesión activa queda invalidada
            assertFalse(repo.sesionActiva)
            assertNull(repo.usuarioEnSesion)
        }
    }

    // ---------- HU03-E02 (Inválido: credencial inactiva / expirada) ----------
    @Test
    fun HU03_E02() {
        // GIVEN: hay sesión activa y conexión a la BBDD, pero la credencial no está activa
        repo.usuarioEnSesion = Usuario(email = "pedroJ@gmail.com")
        repo.conexionDisponible = true
        repo.credencialActiva = false

        // WHEN: intenta cerrar sesión
        // THEN: lanza InactiveCredentialException
        assertThrows(InactiveCredentialException::class.java) {
            runBlocking {
                servicioAutenticacion.cerrarSesion()
            }
        }
        // THEN: no se ejecutó el cierre en el repositorio (el estado no se altera)
        assertTrue(repo.sesionActiva)
    }

    // ---------- HU03-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU03_E03() {
        // GIVEN: hay sesión activa pero NO hay conexión con la BBDD
        repo.usuarioEnSesion = Usuario(email = "pedroJ@gmail.com")
        repo.conexionDisponible = false
        repo.credencialActiva = true

        // WHEN: intenta cerrar sesión
        // THEN: lanza NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking {
                servicioAutenticacion.cerrarSesion()
            }
        }
        // THEN: la sesión no se cierra en el repositorio (el estado no se altera)
        assertTrue(repo.sesionActiva)
    }

    // ---------- HU03-E04 (Inválido: sin sesión activa previa) ----------
    @Test
    fun HU03_E04() {
        // GIVEN: NO existe ninguna sesión activa en el sistema
        repo.usuarioEnSesion = null
        repo.conexionDisponible = true
        repo.credencialActiva = false

        // WHEN: intenta cerrar sesión
        // THEN: lanza SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking {
                servicioAutenticacion.cerrarSesion()
            }
        }
        // THEN: sigue sin haber sesión activa
        assertFalse(repo.sesionActiva)
    }
}