package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.LocalStorageException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.EstadoAplicacion
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryEstadoRepo
import com.example.paradigmasdesoftware.servicio.EstadoAppServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU32 (que el estado de la sesión se cumpla
 * aunque el cierre de la aplicación haya sido involuntario, p. ej. un corte
 * de luz). Usan dobles en memoria (InMemoryEstadoRepo e InMemoryAutRepo): se
 * ejecutan de forma aislada de Firebase y del almacenamiento del dispositivo
 * (patrón Repository). El GIVEN prepara el estado real tras el reinicio
 * (estado previo, almacenamiento local, conexión y sesión perdida) y el THEN
 * verifica que la sesión se restaura o que un error la impide.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class RestaurarSesionAT {

    private lateinit var repoEstado: InMemoryEstadoRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var servicioEstado: EstadoAppServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y del
        // almacenamiento del dispositivo
        repoEstado = InMemoryEstadoRepo()
        repoAut = InMemoryAutRepo()
        servicioEstado = EstadoAppServicio(repoEstado, autenticacionRepo = repoAut)
    }

    // ---------- HU32-E01 (Válido: sesión restaurada tras el cierre) ----------
    @Test
    fun HU32_E01() {
        runBlocking {
            // GIVEN: existe estado previo guardado con la identidad de quien
            // tenía la sesión, el almacenamiento local es funcional y hay
            // conexión con el repositorio tras el reinicio
            repoAut.usuarios["pedro@uji.es"] = Usuario(email = "pedro@uji.es")
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = true
            repoEstado.guardarEstado(EstadoAplicacion(emailSesion = "pedro@uji.es"))
            // La sesión se perdió con el cierre involuntario
            repoAut.sesionActiva = false

            // WHEN: la aplicación vuelve a abrirse y restaura su estado
            val restaurada = servicioEstado.restaurarSesion()

            // THEN: la restauración se confirma
            assertEquals(true, restaurada)
            // Estado: la sesión vuelve a estar activa Y ES DEL MISMO USUARIO
            assertEquals(true, repoAut.sesionActiva)
            assertEquals("pedro@uji.es", repoAut.usuarioEnSesion?.email)
        }
    }

    // ---------- HU32-E02 (Inválido: sin conexión con el repositorio) ----------
    @Test
    fun HU32_E02() {
        runBlocking {
            // GIVEN: existe estado previo y el almacenamiento local es
            // funcional pero no hay conexión con el repositorio
            repoEstado.estadoPrevioGuardado = true
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = false
            repoAut.sesionActiva = false

            // WHEN: se intenta restaurar la sesión tras el reinicio
            // THEN: NO se restaura → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioEstado.restaurarSesion() }
            }
            // Estado: la sesión sigue sin restaurar
            assertEquals(false, repoAut.sesionActiva)
        }
    }

    // ---------- HU32-E03 (Inválido: almacenamiento local dañado) ----------
    @Test
    fun HU32_E03() {
        runBlocking {
            // GIVEN: existe estado previo pero el almacenamiento local ha
            // quedado no funcional o corrupto por la interrupción eléctrica
            repoEstado.estadoPrevioGuardado = true
            repoEstado.almacenamientoLocalFuncional = false
            repoEstado.conexionDisponible = true
            repoAut.sesionActiva = false

            // WHEN: se intenta leer el estado dañado
            // THEN: NO se restaura → LocalStorageException
            assertThrows(LocalStorageException::class.java) {
                runBlocking { servicioEstado.restaurarSesion() }
            }
            // Estado: no se cargaron datos inconsistentes, la sesión sigue apagada
            assertEquals(false, repoAut.sesionActiva)
        }
    }

    // ---------- HU32-E04 (Inválido: sin estado previo guardado) ----------
    @Test
    fun HU32_E04() {
        runBlocking {
            // GIVEN: no existe ningún estado previo guardado tras reabrir la
            // aplicación (p. ej. después del corte de luz)
            repoEstado.estadoPrevioGuardado = false
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = true
            repoAut.sesionActiva = false

            // WHEN: la aplicación vuelve a abrirse sin historial previo
            val restaurada = servicioEstado.restaurarSesion()

            // THEN: sin excepción → se despliega la configuración por defecto
            assertEquals(false, restaurada)
            // Estado: no hay sesión que restaurar
            assertEquals(false, repoAut.sesionActiva)
        }
    }
}
