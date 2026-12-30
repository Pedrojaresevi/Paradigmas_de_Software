package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.DatabaseConnectionException
import com.example.paradigmasdesoftware.excepciones.DuplicateEntityException
import com.example.paradigmasdesoftware.excepciones.InvalidFormatException
import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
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
 * Pruebas de aceptación de la HU05 (modificar los datos de la cuenta).
 * Usan dobles en memoria (InMemoryCuentaRepo e InMemoryAutRepo): se ejecutan
 * de forma aislada de Firebase (patrón Repository). El GIVEN prepara el estado
 * real (cuentas registradas, sesión, conexión) y el THEN verifica que un error
 * no altera el estado del repositorio.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class ModificarCuentaAT {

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

    // ---------- HU05-E01 (Válido: Modificación exitosa) ----------
    @Test
    fun HU05_E01() {
        runBlocking {
            // GIVEN: hay sesión activa, el usuario está registrado, el formato
            // es válido, no hay duplicados y hay conexión a la BBDD; tiene
            // además sus datos y su preferencia de ruta en la aplicación
            val emailActual = "rayanD@gmail.com"
            val nuevoEmail = "rayan_nuevo@gmail.com"
            val otroEmail = "pedroJ@gmail.com"
            repoCuenta.usuarios[emailActual] = Usuario(email = emailActual)
            repoCuenta.usuarios[otroEmail] = Usuario(email = otroEmail)
            // la sesión es SUYA: es rayanD quien está logueado (con su
            // sesión PERSISTIDA también, que modificarDatos debe reetiquetar)
            repoAuth.usuarioEnSesion = Usuario(email = emailActual)
            repoAuth.sesionPersistida = Usuario(email = emailActual)
            repoLugar.lugares[claveLugar(emailActual, "Valencia")] = LugarInteres(
                nombre = "Valencia",
                latitud = 39.4699,
                longitud = -0.3763,
                emailUsuario = emailActual
            )
            repoVehiculo.vehiculos["1234ABC"] = Vehiculo(
                matricula = "1234ABC",
                marca = "Seat",
                modelo = "León",
                emailUsuario = emailActual
            )
            repoRuta.guardarRuta(
                RutaGuardada(
                    nombre = "Ir a la playa",
                    ruta = Ruta(
                        origen = "Playa de Burriana",
                        destino = "Castillo de Sagunto",
                        metodoMovilidad = "coche",
                        distanciaKm = 12.4,
                        duracionMinutos = 18.0
                    ),
                    emailUsuario = emailActual
                )
            )
            repoFavorito.marcarFavorito(emailActual, "lugar", "Valencia")
            repoRuta.guardarTipoRutaPorDefecto(emailActual, "rapida")
            repoRuta.guardarVehiculoPorDefecto(
                emailActual,
                Vehiculo(matricula = "1234ABC", marca = "Seat", modelo = "León", emailUsuario = emailActual)
            )
            repoRuta.guardarModoMovilidadPorDefecto(emailActual, "bicicleta")

            // GIVEN: y OTRA PERSONA tiene también sus datos en la aplicación
            repoLugar.lugares[claveLugar(otroEmail, "Bilbao")] = LugarInteres(
                nombre = "Bilbao",
                latitud = 43.2630,
                longitud = -2.9350,
                emailUsuario = otroEmail
            )
            repoRuta.guardarTipoRutaPorDefecto(otroEmail, "economica")
            // ...y además un lugar y una ruta HOMÓNIMOS a los de rayanD
            // (mismo nombre, distinto dueño): el reetiquetado no debe
            // pisarlos ni colisionar con ellos
            repoLugar.lugares[claveLugar(otroEmail, "Valencia")] = LugarInteres(
                nombre = "Valencia",
                latitud = 39.9999,
                longitud = -0.1111,
                emailUsuario = otroEmail
            )
            repoRuta.guardarRuta(
                RutaGuardada(
                    nombre = "Ir a la playa",
                    ruta = Ruta(
                        origen = "Bilbao",
                        destino = "Sagunto",
                        metodoMovilidad = "coche",
                        distanciaKm = 5.0,
                        duracionMinutos = 10.0
                    ),
                    emailUsuario = otroEmail
                )
            )
            repoRuta.guardarVehiculoPorDefecto(
                otroEmail,
                Vehiculo(matricula = "5555XYZ", marca = "Renault", modelo = "Clio", emailUsuario = otroEmail)
            )
            repoRuta.guardarModoMovilidadPorDefecto(otroEmail, "coche")

            // WHEN: Se confirman los cambios
            val resultado = servicioCuenta.modificarDatos(emailActual, nuevoEmail)

            // THEN: El sistema actualiza la información con el nuevo correo
            assertTrue(resultado)
            assertTrue(repoCuenta.usuarios.containsKey(nuevoEmail))
            assertFalse(repoCuenta.usuarios.containsKey(emailActual))

            // THEN: la SESIÓN pasa a identificarse con el correo nuevo (si
            // no, el usuario perdería el acceso a sus datos al cambiarlo)
            assertEquals(nuevoEmail, repoAuth.usuarioEnSesion?.email)
            assertEquals(nuevoEmail, repoAuth.sesionPersistida?.email)

            // THEN: TODOS sus datos quedan reetiquetados con el correo nuevo
            // (el correo es la llave de propiedad: nada queda huérfano)
            assertEquals(nuevoEmail, repoLugar.lugares[claveLugar(nuevoEmail, "Valencia")]?.emailUsuario)
            assertEquals(nuevoEmail, repoVehiculo.vehiculos["1234ABC"]?.emailUsuario)
            // la ruta reetiquetada se busca por nombre y dueño (el índice
            // no es estable: reetiquetar puede reordenar la lista)
            assertTrue(
                repoRuta.rutasGuardadas.any {
                    it.nombre == "Ir a la playa" && it.emailUsuario == nuevoEmail
                }
            )
            // THEN: y la ruta bajo el correo VIEJO desaparece (una copia sin
            // borrado dejaría datos huérfanos)
            assertTrue(repoRuta.rutasGuardadas.none { it.emailUsuario == emailActual })
            assertEquals(true, repoFavorito.esFavorito(nuevoEmail, "lugar", "Valencia"))
            assertEquals(0, repoFavorito.listarFavoritos(emailActual).size)
            assertEquals("rapida", repoRuta.consultarTipoRutaPorDefecto(nuevoEmail))
            assertNull(repoRuta.consultarTipoRutaPorDefecto(emailActual))
            // THEN: también sus PREFERENCIAS quedan reetiquetadas al correo
            // nuevo y ya no existen bajo el viejo (nada queda huérfano)
            assertEquals(nuevoEmail, repoRuta.consultarVehiculoPorDefecto(nuevoEmail)?.emailUsuario)
            assertNull(repoRuta.consultarVehiculoPorDefecto(emailActual))
            assertEquals("bicicleta", repoRuta.consultarModoMovilidadPorDefecto(nuevoEmail))
            assertNull(repoRuta.consultarModoMovilidadPorDefecto(emailActual))

            // THEN: los datos de OTRA PERSONA siguen con su correo intactos
            assertEquals(otroEmail, repoLugar.lugares[claveLugar(otroEmail, "Bilbao")]?.emailUsuario)
            assertEquals("economica", repoRuta.consultarTipoRutaPorDefecto(otroEmail))
            assertEquals("5555XYZ", repoRuta.consultarVehiculoPorDefecto(otroEmail)?.matricula)
            assertEquals("coche", repoRuta.consultarModoMovilidadPorDefecto(otroEmail))
            // THEN: ...y sus datos HOMÓNIMOS a los de rayanD siguen siendo
            // suyos: el reetiquetado no crea colisiones con ellos
            assertEquals(otroEmail, repoLugar.lugares[claveLugar(otroEmail, "Valencia")]?.emailUsuario)
            assertTrue(
                repoRuta.rutasGuardadas.any {
                    it.nombre == "Ir a la playa" && it.emailUsuario == otroEmail
                }
            )
            // THEN: la clave vieja de sus datos ya no existe (nada queda
            // huérfano bajo el correo anterior)
            assertNull(repoLugar.lugares[claveLugar(emailActual, "Valencia")])
        }
    }

    // ---------- HU05-E02 (Inválido: Correo ya existe / Duplicado) ----------
    @Test
    fun HU05_E02() {
        // GIVEN: hay sesión activa, pero el correo ya pertenece a otro usuario
        val emailActual = "rayanD@gmail.com"
        val nuevoEmail = "taliaH@gmail.com" // Correo en uso
        runBlocking {
            repoCuenta.usuarios[emailActual] = Usuario(email = emailActual)
            repoCuenta.usuarios[nuevoEmail] = Usuario(email = nuevoEmail)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = emailActual)
        }

        // WHEN: Intenta modificar su correo
        // THEN: Lanza DuplicateEntityException y deniega el cambio
        assertThrows(DuplicateEntityException::class.java) {
            runBlocking { servicioCuenta.modificarDatos(emailActual, nuevoEmail) }
        }
        // THEN: ambas cuentas siguen intactas (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(emailActual))
        assertTrue(repoCuenta.usuarios.containsKey(nuevoEmail))
        assertEquals(2, repoCuenta.usuarios.size)
    }

    // ---------- HU05-E03 (Inválido: Formato de datos no válido) ----------
    @Test
    fun HU05_E03() {
        // GIVEN: hay sesión activa, pero el formato del nuevo correo no es válido
        val emailActual = "rayanD@gmail.com"
        val nuevoEmail = "correo-invalido-sin-arroba"
        runBlocking {
            repoCuenta.usuarios[emailActual] = Usuario(email = emailActual)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = emailActual)
        }

        // WHEN: Intenta modificar su correo
        // THEN: Lanza InvalidFormatException
        assertThrows(InvalidFormatException::class.java) {
            runBlocking { servicioCuenta.modificarDatos(emailActual, nuevoEmail) }
        }
        // THEN: el correo original sigue intacto (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(emailActual))
        assertFalse(repoCuenta.usuarios.containsKey(nuevoEmail))
    }

    // ---------- HU05-E04 (Inválido: Fallo de conexión a BBDD) ----------
    @Test
    fun HU05_E04() {
        // GIVEN: hay sesión activa pero el repositorio NO se conecta a la BBDD
        val emailActual = "rayanD@gmail.com"
        val nuevoEmail = "rayan_nuevo@gmail.com"
        runBlocking {
            repoCuenta.usuarios[emailActual] = Usuario(email = emailActual)
            // la sesión es SUYA: es rayanD quien está logueado
            repoAuth.usuarioEnSesion = Usuario(email = emailActual)
        }
        repoCuenta.conexionDisponible = false

        // WHEN: Intenta modificar su correo
        // THEN: Lanza DatabaseConnectionException
        assertThrows(DatabaseConnectionException::class.java) {
            runBlocking { servicioCuenta.modificarDatos(emailActual, nuevoEmail) }
        }
        // THEN: el correo original sigue intacto (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(emailActual))
        assertFalse(repoCuenta.usuarios.containsKey(nuevoEmail))
    }

    // ---------- HU05-E05 (Inválido: Sin sesión activa) ----------
    @Test
    fun HU05_E05() {
        // GIVEN: se solicita la modificación sin contar con una sesión activa
        val emailActual = "rayanD@gmail.com"
        val nuevoEmail = "rayan_nuevo@gmail.com"
        runBlocking {
            repoCuenta.usuarios[emailActual] = Usuario(email = emailActual)
            repoAuth.sesionActiva = false
        }

        // WHEN: Intenta modificar su correo
        // THEN: Lanza SessionNotActiveException
        assertThrows(SessionNotActiveException::class.java) {
            runBlocking { servicioCuenta.modificarDatos(emailActual, nuevoEmail) }
        }
        // THEN: el correo original sigue intacto (el estado no se altera)
        assertTrue(repoCuenta.usuarios.containsKey(emailActual))
        assertFalse(repoCuenta.usuarios.containsKey(nuevoEmail))
    }

    // ---------- HU05-E06 (Inválido: la cuenta es de otra persona) ----------
    @Test
    fun HU05_E06() {
        // GIVEN: ana está registrada y logueada, pero se intenta cambiar el
        // correo de OTRA persona (pedro)
        val emailAna = "ana@uji.es"
        val emailPedro = "pedro@uji.es"
        val nuevoEmail = "pedro_nuevo@gmail.com"
        runBlocking {
            repoCuenta.usuarios[emailAna] = Usuario(email = emailAna)
            repoCuenta.usuarios[emailPedro] = Usuario(email = emailPedro)
            repoAuth.usuarioEnSesion = Usuario(email = emailAna)
        }

        // WHEN: se intenta modificar la cuenta de PEDRO estando logueada como ANA
        // THEN: NO se cambia: nadie puede modificar una cuenta ajena → NotAccountOwnerException
        assertThrows(NotAccountOwnerException::class.java) {
            runBlocking { servicioCuenta.modificarDatos(emailPedro, nuevoEmail) }
        }
        // THEN: ambas cuentas siguen intactas (nadie las alteró)
        assertTrue(repoCuenta.usuarios.containsKey(emailPedro))
        assertTrue(repoCuenta.usuarios.containsKey(emailAna))
        assertFalse(repoCuenta.usuarios.containsKey(nuevoEmail))
        assertEquals(2, repoCuenta.usuarios.size)
    }

    // ---------- HU05-E07 (Válido: el registro reconoce el correo nuevo) ----------
    @Test
    fun HU05_E07() {
        // GIVEN: rayanD está registrada con su contraseña (también en el
        // repositorio de cuentas, que es donde modificarDatos busca la cuenta)
        // y tiene la sesión abierta
        val emailViejo = "rayanD@gmail.com"
        val nuevoEmail = "rayan_nuevo@gmail.com"
        val contraseña = "secreta123"
        runBlocking {
            repoAuth.registrar(emailViejo, contraseña)
            repoCuenta.usuarios[emailViejo] = Usuario(email = emailViejo)
            // inicia sesión con la API real: fija la sesión ACTIVA y la
            // PERSISTIDA, que modificarDatos debe reetiquetar ambas
            repoAuth.iniciarSesion(emailViejo, contraseña)

            // WHEN: confirma el cambio de correo
            servicioCuenta.modificarDatos(emailViejo, nuevoEmail)

            // THEN: la sesión sigue siendo la del usuario, con el correo nuevo
            assertEquals(nuevoEmail, repoAuth.usuarioEnSesion?.email)
            assertEquals(nuevoEmail, repoAuth.sesionPersistida?.email)
            // THEN: el REGISTRO de autenticación reconoce el correo nuevo y
            // ya no contiene el viejo (usuarios y contraseña reetiquetados)
            assertTrue(repoAuth.usuarios.containsKey(nuevoEmail))
            assertFalse(repoAuth.usuarios.containsKey(emailViejo))
            assertEquals(contraseña, repoAuth.contraseñas[nuevoEmail])
            assertFalse(repoAuth.contraseñas.containsKey(emailViejo))

            // WHEN: cierra sesión e intenta entrar con el correo nuevo
            repoAuth.cerrarSesion()
            val usuario = repoAuth.iniciarSesion(nuevoEmail, contraseña)
            // THEN: el inicio de sesión con el correo nuevo tiene éxito
            assertEquals(nuevoEmail, usuario.email)
        }
        // THEN: con el correo viejo ya no se puede entrar → UserNotFoundException
        assertThrows(UserNotFoundException::class.java) {
            runBlocking { repoAuth.iniciarSesion(emailViejo, contraseña) }
        }
    }
}
