package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidVehicleDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryEnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryPrecioCombustibleRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.servicio.RutaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU27 (establecer un vehículo/modo de transporte
 * por defecto para el cálculo de rutas). Usa un doble en memoria
 * (InMemoryRutaRepo): se ejecuta de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (conexión y selección del
 * vehículo) y el THEN verifica que la preferencia queda guardada y consultable
 * o que un error no la persiste.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU27.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EstablecerVehiculoPorDefectoAT {

    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoEnrutamiento: InMemoryEnrutamientoRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var servicioRuta: RutaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase y de la API
        repoRuta = InMemoryRutaRepo()
        repoLugar = InMemoryLugarInteresRepo()
        repoEnrutamiento = InMemoryEnrutamientoRepo()
        repoAut = InMemoryAutRepo()
        servicioRuta = RutaServicio(
            repoRuta,
            repoLugar,
            repoEnrutamiento,
            autenticacionRepo = repoAut,
            precioCombustibleRepo = InMemoryPrecioCombustibleRepo(),
            favoritoRepo = InMemoryFavoritoRepo()
        )
    }

    private fun vehiculoDePrueba() = Vehiculo(
        matricula = "1234ABC",
        marca = "Seat",
        modelo = "León"
    )

    private fun lugar(nombre: String) = LugarInteres(
        nombre = nombre,
        latitud = 39.8667,
        longitud = -0.0833,
        emailUsuario = "ana@uji.es"
    )

    /** Los dos puntos de una ruta de prueba están dados de alta en la BBDD. */
    private fun registrarLugares() {
        repoLugar.lugares["Playa de Burriana"] = lugar("Playa de Burriana")
        repoLugar.lugares["Castillo de Sagunto"] = lugar("Castillo de Sagunto")
    }

    // ---------- HU27-E01 (Válido: preferencia guardada con éxito) ----------
    @Test
    fun HU27_E01() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD y el usuario selecciona un
            // vehículo/método de transporte válido
            repoRuta.conexionDisponible = true
            val vehiculo = vehiculoDePrueba()

            // WHEN: se guarda la preferencia de vehículo por defecto
            val guardado = servicioRuta.establecerVehiculoPorDefecto(vehiculo)

            // THEN: la preferencia queda almacenada y es consultable para
            // futuros cálculos de rutas
            assertTrue(guardado)
            assertEquals(vehiculo, repoRuta.vehiculoPorDefecto)
            assertEquals(vehiculo, repoRuta.consultarVehiculoPorDefecto())

            // WHEN: además se guarda un MODO DE TRANSPORTE suelto ("bicicleta"
            // no es un vehículo con matrícula, pero sí una opción válida)
            val modoGuardado = servicioRuta.establecerVehiculoPorDefecto(
                vehiculo = null,
                modoMovilidad = "bicicleta"
            )

            // THEN: el modo también queda almacenado y consultable
            assertTrue(modoGuardado)
            assertEquals("bicicleta", repoRuta.modoMovilidadPorDefecto)
            assertEquals("bicicleta", repoRuta.consultarModoMovilidadPorDefecto())

            // WHEN: se pide una ruta SIN indicar el método de movilidad
            registrarLugares()
            val ruta = servicioRuta.obtenerRuta(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto"
            )

            // THEN: se aplica SOLA la preferencia guardada (bicicleta)
            assertEquals("bicicleta", ruta.metodoMovilidad)
        }
    }

    // ---------- HU27-E02 (Inválido: selección no válida) ----------
    @Test
    fun HU27_E02() {
        runBlocking {
            // GIVEN: hay conexión pero el usuario no selecciona ningún
            // vehículo/método de transporte (selección vacía)
            repoRuta.conexionDisponible = true

            // WHEN: se intenta guardar la preferencia sin selección válida
            // THEN: NO se guarda → InvalidVehicleDataException
            assertThrows(InvalidVehicleDataException::class.java) {
                runBlocking { servicioRuta.establecerVehiculoPorDefecto(null) }
            }
            // THEN: no se confirma ninguna preferencia por defecto
            assertNull(repoRuta.vehiculoPorDefecto)
            assertNull(repoRuta.modoMovilidadPorDefecto)
        }
    }

    // ---------- HU27-E03 (Inválido: sin conexión a la BBDD) ----------
    @Test
    fun HU27_E03() {
        runBlocking {
            // GIVEN: el vehículo seleccionado es válido pero falla la
            // comunicación con la base de datos
            repoRuta.conexionDisponible = false
            val vehiculo = vehiculoDePrueba()

            // WHEN: se intenta guardar la preferencia
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.establecerVehiculoPorDefecto(vehiculo) }
            }
            // THEN: el guardado no se confirma en el servidor
            assertNull(repoRuta.vehiculoPorDefecto)
        }
    }
}
