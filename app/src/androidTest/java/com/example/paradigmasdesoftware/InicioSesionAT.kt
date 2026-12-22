package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU02 (inicio de sesión de usuarios).
 * Usan un doble en memoria (InMemoryAutRepo): se ejecutan de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio y el THEN verifica que un error no lo altera.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class InicioSesionAT {

    private lateinit var repo: InMemoryAutRepo
    private lateinit var servicioAutenticacion: AutenticacionServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repo = InMemoryAutRepo()
        servicioAutenticacion = AutenticacionServicio(repo)
    }

    // ---------- HU02-E01 (Válido) ----------
    @Test
    fun HU02_E01() {
        runBlocking {
            // GIVEN: hay conexión y el usuario está registrado con su contraseña
            val email = "pedro@example.com"
            val contraseña = "12345678"
            repo.registrar(email, contraseña)

            // WHEN: se intenta iniciar sesión
            val usuario = servicioAutenticacion.iniciarSesion(email, contraseña)

            // THEN: la sesión se inicia, se devuelve el usuario y la sesión
            // queda activa en el repositorio
            assertNotNull(usuario)
            assertEquals(email, usuario.email)
            assertTrue(repo.sesionActiva)
        }
    }

    // ---------- HU02-E02 (Inválido: contraseña no válida) ----------
    @Test
    fun HU02_E02() {
        // GIVEN: hay conexión, el usuario está registrado y el email es válido,
        //        pero la contraseña es incorrecta
        runBlocking { repo.registrar("pedro@example.com", "12345678") }

        // WHEN: se intenta iniciar sesión con otra contraseña
        // THEN: la sesión NO se inicia → WrongPasswordException
        assertThrows(WrongPasswordException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion("pedro@example.com", "clave-incorrecta")
            }
        }
        // THEN: la sesión sigue inactiva (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }

    // ---------- HU02-E03 (Inválido: email no válido) ----------
    @Test
    fun HU02_E03() {
        // GIVEN: hay conexión y un email sin formato válido
        // WHEN: se intenta iniciar sesión
        // THEN: la sesión NO se inicia → InvalidEmailException
        assertThrows(InvalidEmailException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion("esto-no-es-un-email", "12345678")
            }
        }
        // THEN: la sesión sigue inactiva (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }

    // ---------- HU02-E04 (Inválido: no registrado en la BBDD) ----------
    @Test
    fun HU02_E04() {
        // GIVEN: hay conexión pero el usuario NO está registrado en el repositorio
        // WHEN: se intenta iniciar sesión
        // THEN: la sesión NO se inicia → UserNotFoundException
        assertThrows(UserNotFoundException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion("no-existe@example.com", "12345678")
            }
        }
        // THEN: la sesión sigue inactiva (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }
}
