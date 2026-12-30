package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.claveLugar
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryCuentaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.CuentaServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoVehiculo: InMemoryVehiculoRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var servicioCuenta: CuentaServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoCuenta = InMemoryCuentaRepo()
        repoAuth = InMemoryAutRepo()
        repoLugar = InMemoryLugarInteresRepo()
        repoVehiculo = InMemoryVehiculoRepo()
        repoRuta = InMemoryRutaRepo()
        repoFavorito = InMemoryFavoritoRepo()
        servicioCuenta = CuentaServicio(
            repoCuenta,
            repoAuth,
            repoLugar,
            repoVehiculo,
            repoRuta,
            repoFavorito
        )
    }

    /**
     * Rellena el repositorio con datos PROPIOS del usuario indicado: un
     * lugar, un vehículo, una ruta guardada y un favorito. Las claves se
     * reciben para poder sembrar TAMBIÉN los datos de otra persona (HU04-E01)
     * sin que se solapen con los del usuario principal.
     */
    private suspend fun crearDatosDelUsuario(
        email: String,
        nombreLugar: String = "Valencia",
        matricula: String = "1234ABC",
        nombreRuta: String = "Ir a la playa"
    ) {
        repoLugar.lugares[claveLugar(email, nombreLugar)] = LugarInteres(
            nombre = nombreLugar,
            latitud = 39.4699,
            longitud = -0.3763,
            emailUsuario = email
        )
        repoVehiculo.vehiculos[matricula] = Vehiculo(
            matricula = matricula,
            marca = "Seat",
            modelo = "León",
            emailUsuario = email
        )
        repoRuta.guardarRuta(
            RutaGuardada(
                nombre = nombreRuta,
                ruta = Ruta(
                    origen = "Playa de Burriana",
                    destino = "Castillo de Sagunto",
                    metodoMovilidad = "coche",
                    distanciaKm = 12.4,
                    duracionMinutos = 18.0
                ),
                emailUsuario = email
            )
        )
        repoFavorito.marcarFavorito(email, "lugar", nombreLugar)
    }

    // ---------- HU04-E01 (Válido: Eliminación confirmada) ----------
    @Test
    fun HU04_E01() {
        runBlocking {
            // GIVEN: el usuario está registrado y hay sesión activa;
            // acepta la confirmación del aviso de eliminación y tiene datos
            // propios en la aplicación, además de su preferencia de ruta
            val email = "rayanD@gmail.com"
            repoCuenta.usuarios[email] = Usuario(email = email)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = email)
            val confirmacion = true
            crearDatosDelUsuario(email)
            repoRuta.guardarTipoRutaPorDefecto(email, "rapida")
            repoRuta.guardarVehiculoPorDefecto(
                email,
                Vehiculo(matricula = "1234ABC", marca = "Seat", modelo = "León", emailUsuario = email)
            )
            repoRuta.guardarModoMovilidadPorDefecto(email, "bicicleta")

            // GIVEN: y OTRA PERSONA tiene también sus datos en la aplicación
            val otroEmail = "pedroJ@gmail.com"
            repoCuenta.usuarios[otroEmail] = Usuario(email = otroEmail)
            crearDatosDelUsuario(
                otroEmail,
                nombreLugar = "Bilbao",
                matricula = "5555XYZ",
                nombreRuta = "Ruta de Pedro"
            )
            // ...y además datos HOMÓNIMOS a los de rayanD (mismo nombre,
            // distinto dueño): si el borrado no respeta al propietario, los
            // de pedro desaparecerían junto con los de rayanD
            crearDatosDelUsuario(
                otroEmail,
                nombreLugar = "Valencia",
                matricula = "7777WWW",
                nombreRuta = "Ir a la playa"
            )
            repoRuta.guardarTipoRutaPorDefecto(otroEmail, "economica")
            repoRuta.guardarVehiculoPorDefecto(
                otroEmail,
                Vehiculo(matricula = "5555XYZ", marca = "Renault", modelo = "Clio", emailUsuario = otroEmail)
            )
            repoRuta.guardarModoMovilidadPorDefecto(otroEmail, "coche")

            // WHEN: se trata de borrar la cuenta
            val resultado = servicioCuenta.eliminarCuenta(email, confirmacion)

            // THEN: la cuenta se elimina correctamente
            assertTrue(resultado)
            assertFalse(repoCuenta.usuarios.containsKey(email))
            // THEN: JUNTO CON TODOS SUS DATOS ASOCIADOS no queda nada SUYO
            assertTrue(repoLugar.lugares.values.none { it.emailUsuario == email })
            assertTrue(repoVehiculo.vehiculos.values.none { it.emailUsuario == email })
            assertTrue(repoRuta.rutasGuardadas.none { it.emailUsuario == email })
            assertEquals(0, repoFavorito.listarFavoritos(email).size)
            // ...tampoco sus preferencias por defecto (HU27 y HU28)
            assertNull(repoRuta.consultarVehiculoPorDefecto(email))
            assertNull(repoRuta.consultarModoMovilidadPorDefecto(email))
            assertNull(repoRuta.consultarTipoRutaPorDefecto(email))
            // THEN: y se CIERRA LA SESIÓN ACTIVA (HU04-E01 Then del PDF:
            // "cierra la sesión activa")
            assertFalse(repoAuth.sesionActiva)
            // THEN: los datos de OTRA PERSONA permanecen intactos (una
            // implementación que borrara todo lo que hay en la BBDD no sirve)
            assertTrue(repoCuenta.usuarios.containsKey(otroEmail))
            assertTrue(repoLugar.lugares.containsKey(claveLugar(otroEmail, "Bilbao")))
            assertTrue(repoVehiculo.vehiculos.containsKey("5555XYZ"))
            assertTrue(repoRuta.rutasGuardadas.any { it.nombre == "Ruta de Pedro" })
            assertEquals(true, repoFavorito.esFavorito(otroEmail, "lugar", "Bilbao"))
            assertEquals("economica", repoRuta.consultarTipoRutaPorDefecto(otroEmail))
            assertEquals("5555XYZ", repoRuta.consultarVehiculoPorDefecto(otroEmail)?.matricula)
            assertEquals("coche", repoRuta.consultarModoMovilidadPorDefecto(otroEmail))
            // THEN: ...INCLUSO sus datos HOMÓNIMOS a los de rayanD (mismo
            // nombre, distinto dueño) siguen intactos: solo se borró lo SUYO
            assertFalse(repoLugar.lugares.containsKey(claveLugar(email, "Valencia")))
            assertTrue(repoLugar.lugares.containsKey(claveLugar(otroEmail, "Valencia")))
            assertTrue(
                repoRuta.rutasGuardadas.any {
                    it.nombre == "Ir a la playa" && it.emailUsuario == otroEmail
                }
            )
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
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = email)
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

    // ---------- HU04-E04 (Inválido: la cuenta es de otra persona) ----------
    @Test
    fun HU04_E04() {
        // GIVEN: ana está registrada y logueada, pero se intenta borrar la
        // cuenta de OTRA persona (pedro)
        val emailAna = "ana@uji.es"
        val emailPedro = "pedro@uji.es"
        runBlocking {
            repoCuenta.usuarios[emailAna] = Usuario(email = emailAna)
            repoCuenta.usuarios[emailPedro] = Usuario(email = emailPedro)
            repoAuth.usuarioEnSesion = Usuario(email = emailPedro)
        }

        // WHEN: se intenta eliminar la cuenta de ANA estando logueado como PEDRO
        // THEN: NO se borra: nadie puede eliminar una cuenta ajena → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioCuenta.eliminarCuenta(emailAna, true) }
        }
        // THEN: la cuenta ajena sigue intacta (nadie la alteró)
        assertTrue(repoCuenta.usuarios.containsKey(emailAna))
        assertTrue(repoCuenta.usuarios.containsKey(emailPedro))
    }
}
