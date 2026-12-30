package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.excepciones.WrongPasswordException
import com.example.paradigmasdesoftware.modelo.Usuario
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
 * Pruebas de aceptación de la HU02 (inicio de sesión).
 * Usan un doble en memoria (InMemoryAutRepo): se ejecutan de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio y el THEN verifica que un error no abre ninguna sesión.
 */
@RunWith(AndroidJUnit4::class)
class InicioSesionAT {

    private lateinit var repo: InMemoryAutRepo
    private lateinit var servicioAutenticacion: AutenticacionServicio

    @Before
    fun setUp() {
        repo = InMemoryAutRepo()
        servicioAutenticacion = AutenticacionServicio(repo)
    }

    // ---------- HU02-E01 (Válido: credenciales correctas) ----------
    @Test
    fun HU02_E01() {
        runBlocking {
            // GIVEN: existe un usuario registrado con correo y contraseña válidos
            val email = "rayanD@gmail.com"
            val contraseña = "31!AY?D"
            repo.usuarios[email] = Usuario(email = email)
            repo.contraseñas[email] = contraseña

            // WHEN: el usuario inicia sesión con sus credenciales
            val usuario = servicioAutenticacion.iniciarSesion(email, contraseña)

            // THEN: el inicio de sesión es válido y la sesión queda activa
            assertNotNull(usuario)
            assertEquals(email, usuario.email)
            assertTrue(repo.sesionActiva)
        }
    }

    // ---------- HU02-E02 (Inválido: contraseña errónea) ----------
    @Test
    fun HU02_E02() {
        // GIVEN: el usuario existe en la BBDD con otra contraseña
        val email = "rayanD@gmail.com"
        repo.usuarios[email] = Usuario(email = email)
        repo.contraseñas[email] = "31!AY?D"

        // WHEN: introduce una contraseña incorrecta
        // THEN: lanza WrongPasswordException
        assertThrows(WrongPasswordException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion(email, "1234")
            }
        }
        // THEN: no se inicia ninguna sesión (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }

    // ---------- HU02-E03 (Inválido: formato de email incorrecto) ----------
    @Test
    fun HU02_E03() {
        // GIVEN: un correo electrónico sin formato válido
        // WHEN: intenta iniciar sesión
        // THEN: lanza InvalidEmailException antes de consultar la BBDD
        assertThrows(InvalidEmailException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion("esto-no-es-un-email", "31!AY?D")
            }
        }
        // THEN: no se inicia ninguna sesión (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }

    // ---------- HU02-E04 (Inválido: usuario no registrado en la BBDD) ----------
    @Test
    fun HU02_E04() {
        // GIVEN: el usuario NO está registrado en el repositorio
        // WHEN: intenta iniciar sesión con un correo inexistente
        // THEN: lanza UserNotFoundException
        assertThrows(UserNotFoundException::class.java) {
            runBlocking {
                servicioAutenticacion.iniciarSesion("noexiste@gmail.com", "31!AY?D")
            }
        }
        // THEN: no se inicia ninguna sesión (el estado no se altera)
        assertFalse(repo.sesionActiva)
    }
}