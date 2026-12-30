package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.InvalidRouteDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.claveLugar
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU28 (establecer un tipo de ruta — más
 * rápida, más corta o más económica — por defecto en el cálculo de rutas).
 * Usa un doble en memoria (InMemoryRutaRepo): se ejecuta de forma aislada de
 * Firebase (patrón Repository). El GIVEN prepara el estado real (conexión y
 * selección del criterio) y el THEN verifica que la preferencia queda
 * guardada y consultable o que un error no la persiste.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU28.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class EstablecerTipoRutaPorDefectoAT {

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

    private fun lugar(nombre: String) = LugarInteres(
        nombre = nombre,
        latitud = 39.8667,
        longitud = -0.0833,
        emailUsuario = "ana@uji.es"
    )

    // ---------- HU28-E01 (Válido: preferencia guardada con éxito) ----------
    @Test
    fun HU28_E01() {
        runBlocking {
            // GIVEN: hay sesión activa (el usuario es ana@uji.es), hay
            // conexión a la BBDD y selecciona un criterio válido (los tres)
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true

            // WHEN: se guarda la preferencia de tipo de ruta por defecto
            val rapida = servicioRuta.establecerTipoRutaPorDefecto("rapida")
            val corta = servicioRuta.establecerTipoRutaPorDefecto("corta")
            val economica = servicioRuta.establecerTipoRutaPorDefecto("economica")

            // THEN: los tres registros se confirman
            assertEquals(true, rapida)
            assertEquals(true, corta)
            assertEquals(true, economica)
            // Estado: la última preferencia queda registrada EN SU CUENTA para
            // ser aplicada por defecto en sus nuevas búsquedas
            assertEquals("economica", repoRuta.consultarTipoRutaPorDefecto("ana@uji.es"))
            assertEquals("economica", servicioRuta.obtenerTipoRutaPorDefecto())

            // WHEN: se deja "rapida" como preferencia y se pide una ruta SIN
            // indicar el criterio a mano
            servicioRuta.establecerTipoRutaPorDefecto("rapida")
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")
            repoLugar.lugares[claveLugar("ana@uji.es", "Castillo de Sagunto")] = lugar("Castillo de Sagunto")
            val ruta = servicioRuta.obtenerRutaOptimizada(
                origen = "Playa de Burriana",
                destino = "Castillo de Sagunto",
                metodoMovilidad = "coche"
            )

            // THEN: se aplica SOLA la preferencia guardada: "rapida" devuelve
            // la variante de menor duración (15 min en el doble de la API)
            assertEquals(15.0, ruta.duracionMinutos, 0.0001)
        }
    }

    // ---------- HU28-E04 (Válido: preferencias aisladas por usuario) ----------
    @Test
    fun HU28_E04() {
        runBlocking {
            // GIVEN: ana deja "rapida" como tipo de ruta por defecto
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true
            servicioRuta.establecerTipoRutaPorDefecto("rapida")

            // WHEN: inicia sesión otra persona (pedro@uji.es) y consulta
            repoAut.usuarioEnSesion = Usuario(email = "pedro@uji.es")

            // THEN: el criterio de ANA NO SE HEREDA: cada cuenta tiene el suyo
            assertNull(repoRuta.consultarTipoRutaPorDefecto("pedro@uji.es"))
            assertNull(servicioRuta.obtenerTipoRutaPorDefecto())
            // Estado: la preferencia de ana sigue intacta en su cuenta
            assertEquals("rapida", repoRuta.consultarTipoRutaPorDefecto("ana@uji.es"))
        }
    }

    // ---------- HU28-E02 (Inválido: tipo de ruta no soportado) ----------
    @Test
    fun HU28_E02() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión a la BBDD pero el tipo de
            // ruta seleccionado no cumple las opciones válidas del sistema
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = true

            // WHEN: se intenta guardar un criterio no contemplado
            // THEN: NO se guarda → InvalidRouteDataException
            assertThrows(InvalidRouteDataException::class.java) {
                runBlocking { servicioRuta.establecerTipoRutaPorDefecto("teleportacion") }
            }
            // Estado: no se guardó ninguna configuración de enrutamiento inválida
            assertNull(repoRuta.consultarTipoRutaPorDefecto("ana@uji.es"))
        }
    }

    // ---------- HU28-E03 (Inválido: fallo de conexión con la BBDD) ----------
    @Test
    fun HU28_E03() {
        runBlocking {
            // GIVEN: el tipo de ruta es válido pero se produce un fallo de
            // conexión con la base de datos
            repoAut.sesionActiva = true
            repoRuta.conexionDisponible = false

            // WHEN: se intenta guardar la preferencia sin conexión
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioRuta.establecerTipoRutaPorDefecto("rapida") }
            }
            // Estado: la preferencia no se persistió (integridad de los ajustes)
            assertNull(repoRuta.consultarTipoRutaPorDefecto("ana@uji.es"))
        }
    }
}
