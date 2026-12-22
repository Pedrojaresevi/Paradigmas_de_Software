package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidEmailException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.UserAlreadyExistsException
import com.example.paradigmasdesoftware.excepciones.WeakPasswordException
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU01 (registro de usuarios).
 * Usan un doble en memoria (InMemoryAutRepo): se ejecutan de forma aislada
 * de Firebase (patrón Repository). El GIVEN prepara el estado real del
 * repositorio y el THEN verifica que un error no lo altera.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class AutenticacionUsuarioAT {

    private lateinit var repo: InMemoryAutRepo
    private lateinit var servicioAutenticacion: AutenticacionServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repo = InMemoryAutRepo()
        servicioAutenticacion = AutenticacionServicio(repo)
    }

    // ---------- HU01-E01 (Válido) ----------
    @Test
    fun HU01_E01() {
        runBlocking {
            // GIVEN: hay conexión, usuario con email válido y contraseña válida
            val email = "pedro@example.com"
            val contraseña = "12345678"

            // WHEN: se intenta registrarse
            val usuario = servicioAutenticacion.registrar(email, contraseña)

            // THEN: el registro es válido, se devuelve el usuario y queda
            // registrado en el repositorio
            assertNotNull(usuario)
            assertEquals(email, usuario.email)
            assertTrue(repo.usuarios.containsKey(email))
        }
    }

    // ---------- HU01-E02 (Inválido: contraseña no válida) ----------
    @Test
    fun HU01_E02() {
        // GIVEN: hay conexión, usuario válido pero contraseña de 3 caracteres
        // WHEN: se intenta registrarse
        // THEN: el registro NO es válido → WeakPasswordException
        assertThrows(WeakPasswordException::class.java) {
            runBlocking {
                servicioAutenticacion.registrar("pedro@example.com", "abc")
            }
        }
        // THEN: no se registró ningún usuario (el estado no se altera)
        assertTrue(repo.usuarios.isEmpty())
    }

    // ---------- HU01-E03 (Inválido: usuario no válido) ----------
    @Test
    fun HU01_E03() {
        // Caso a: email con formato inválido
        // GIVEN: hay conexión y un email sin formato válido
        // WHEN: se intenta registrarse
        // THEN: el registro NO es válido → InvalidEmailException
        assertThrows(InvalidEmailException::class.java) {
            runBlocking {
                servicioAutenticacion.registrar("esto-no-es-un-email", "12345678")
            }
        }
        // THEN: no se registró ningún usuario (el estado no se altera)
        assertTrue(repo.usuarios.isEmpty())

        // Caso b: usuario ya registrado
        // GIVEN: hay conexión y el usuario ya está registrado en el repositorio
        runBlocking {
            repo.registrar("pedro@example.com", "12345678")
        }
        // WHEN: se intenta registrarse otra vez con el mismo email
        // THEN: el registro NO es válido → UserAlreadyExistsException
        assertThrows(UserAlreadyExistsException::class.java) {
            runBlocking {
                servicioAutenticacion.registrar("pedro@example.com", "12345678")
            }
        }
        // THEN: sigue habiendo un solo usuario (el estado no se altera)
        assertEquals(1, repo.usuarios.size)
    }

    // ---------- HU01-E04 (Inválido: sin conexión) ----------
    @Test
    fun HU01_E04() {
        // GIVEN: NO hay conexión a la BBDD (estado real del repositorio)
        repo.conexionDisponible = false

        // WHEN: se intenta registrarse
        // THEN: el registro NO es válido → NoConnectionException
        assertThrows(NoConnectionException::class.java) {
            runBlocking {
                servicioAutenticacion.registrar("pedro@example.com", "12345678")
            }
        }
        // THEN: no se registró ningún usuario (el estado no se altera)
        assertTrue(repo.usuarios.isEmpty())
    }
}
