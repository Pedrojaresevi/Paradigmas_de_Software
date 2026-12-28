package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.LocalStorageException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.EstadoAplicacion
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryEstadoRepo
import com.example.paradigmasdesoftware.servicio.EstadoAppServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU31 (mantener el estado inicial de la
 * aplicación: al volver a abrirla, contenidos y aspecto idénticos a los de la
 * última sesión). Usa un doble en memoria (InMemoryEstadoRepo): se ejecuta de
 * forma aislada de Firebase y del almacenamiento del dispositivo (patrón
 * Repository). El GIVEN prepara el estado real (estado previo, almacenamiento
 * local y conexión) y el THEN verifica que el estado se restaura o que un
 * error lo impide.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU31.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class RestaurarEstadoAppAT {

    private lateinit var repoEstado: InMemoryEstadoRepo
    private lateinit var servicioEstado: EstadoAppServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase y del dispositivo
        repoEstado = InMemoryEstadoRepo()
        servicioEstado = EstadoAppServicio(repoEstado, autenticacionRepo = InMemoryAutRepo())
    }

    // ---------- HU31-E01 (Válido: restauración exitosa) ----------
    @Test
    fun HU31_E01() {
        runBlocking {
            // GIVEN: existe estado previo guardado con los contenidos y el
            // aspecto reales de la última sesión; el almacenamiento local
            // funciona y hay conexión con el repositorio
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = true
            val estadoPrevio = EstadoAplicacion(
                aspecto = "oscuro",
                lugares = listOf(
                    LugarInteres(
                        nombre = "Valencia",
                        latitud = 39.4699,
                        longitud = -0.3763,
                        emailUsuario = "pedro@uji.es"
                    )
                ),
                vehiculos = listOf(
                    Vehiculo(
                        matricula = "1234ABC",
                        marca = "Seat",
                        modelo = "León",
                        emailUsuario = "pedro@uji.es"
                    )
                ),
                rutas = listOf(
                    RutaGuardada(
                        nombre = "Ir a la playa",
                        ruta = Ruta(
                            origen = "Playa de Burriana",
                            destino = "Castillo de Sagunto",
                            metodoMovilidad = "coche",
                            distanciaKm = 12.4,
                            duracionMinutos = 18.0
                        ),
                        emailUsuario = "pedro@uji.es"
                    )
                ),
                emailSesion = "pedro@uji.es"
            )
            repoEstado.guardarEstado(estadoPrevio)

            // WHEN: se solicita la restauración al iniciar la aplicación
            val restaurado = servicioEstado.restaurarEstadoApp()

            // THEN: lo restaurado es EXACTAMENTE lo que había la última vez
            assertTrue(restaurado)
            assertEquals(estadoPrevio, repoEstado.estadoActual)
            assertEquals("oscuro", repoEstado.estadoActual?.aspecto)
            assertEquals(listOf("Valencia"), repoEstado.estadoActual?.lugares?.map { it.nombre })
        }
    }

    // ---------- HU31-E02 (Inválido: sin conexión con el repositorio) ----------
    @Test
    fun HU31_E02() {
        runBlocking {
            // GIVEN: existe estado previo y el almacenamiento local funciona
            // pero no hay conexión con el repositorio remoto/servidor
            repoEstado.estadoPrevioGuardado = true
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = false

            // WHEN: se solicita la restauración al iniciar la aplicación
            // THEN: NO se restaura → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioEstado.restaurarEstadoApp() }
            }
            // THEN: el estado no se restaura sin validación con el servidor
            assertFalse(repoEstado.estadoRestaurado)
        }
    }

    // ---------- HU31-E03 (Inválido: almacenamiento local caído) ----------
    @Test
    fun HU31_E03() {
        runBlocking {
            // GIVEN: existe estado previo guardado pero el almacenamiento
            // local del dispositivo falla o no es funcional
            repoEstado.estadoPrevioGuardado = true
            repoEstado.almacenamientoLocalFuncional = false
            repoEstado.conexionDisponible = true

            // WHEN: se solicita la restauración al iniciar la aplicación
            // THEN: NO se restaura → LocalStorageException
            assertThrows(LocalStorageException::class.java) {
                runBlocking { servicioEstado.restaurarEstadoApp() }
            }
            // THEN: no se pudo leer la memoria física del dispositivo
            assertFalse(repoEstado.estadoRestaurado)
        }
    }

    // ---------- HU31-E04 (Inválido: primer arranque sin estado previo) ----------
    @Test
    fun HU31_E04() {
        runBlocking {
            // GIVEN: NO existe ningún estado previo guardado (primer uso de la
            // aplicación en el dispositivo), almacenamiento y conexión operativos
            repoEstado.estadoPrevioGuardado = false
            repoEstado.almacenamientoLocalFuncional = true
            repoEstado.conexionDisponible = true

            // WHEN: se inicia la aplicación por primera vez
            val restaurado = servicioEstado.restaurarEstadoApp()

            // THEN: sin excepción, se despliega la configuración inicial por
            // defecto (no hay nada que restaurar)
            assertFalse(restaurado)
            assertFalse(repoEstado.estadoRestaurado)
        }
    }
}
