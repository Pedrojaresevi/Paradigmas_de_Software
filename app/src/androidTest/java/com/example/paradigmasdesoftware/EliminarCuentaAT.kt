package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryCuentaRepo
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
 * Usan dobles en memoria (InMemoryCuentaRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (cuenta registrada, sesión) y el THEN verifica que un error no altera
 * el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EliminarCuentaAT {

    private lateinit var repoCuenta: InMemoryCuentaRepo
    private lateinit var repoAuth: InMemoryAutRepo
    private lateinit var servicioCuenta: CuentaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoCuenta = InMemoryCuentaRepo()
        repoAuth = InMemoryAutRepo()
        servicioCuenta = CuentaServicio(repoCuenta, repoAuth)
    }

    // ---------- HU04-E01 (Válido: Eliminación confirmada) ----------
    @Test
    fun HU04_E01() {
        runBlocking {
            // GIVEN: el usuario está registrado y hay sesión activa;
            // acepta la confirmación del aviso de eliminación
            val email = "rayanD@gmail.com"
            repoCuenta.usuarios[email] = Usuario(email = email)
            repoAuth.sesionActiva = true
            val confirmacion = true

            // WHEN: se trata de borrar la cuenta
            val resultado = servicioCuenta.eliminarCuenta(email, confirmacion)

            // THEN: la cuenta se elimina correctamente
            assertTrue(resultado)
            assertFalse(repoCuenta.usuarios.containsKey(email))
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
            repoAuth.sesionActiva = true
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
}
