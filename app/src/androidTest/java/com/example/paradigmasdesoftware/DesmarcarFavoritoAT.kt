package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.NotFavoriteException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.VehicleNotFoundException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.claveLugar
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryMapaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.FavoritoServicio
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU29 (desmarcar un elemento — lugar de
 * interés, vehículo o ruta — como favorito para quitarlo del inicio del
 * listado). Usan dobles en memoria (InMemoryFavoritoRepo e InMemoryAutRepo):
 * se ejecutan de forma aislada de Firebase (patrón Repository). El GIVEN
 * prepara el estado real (sesión, elemento ya marcado como favorito y
 * conexión) y el THEN verifica que la marca se retira o que un error la
 * deja intacta sin desincronizar el servidor.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class DesmarcarFavoritoAT {

    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var repoLugar: InMemoryLugarInteresRepo
    private lateinit var repoVehiculo: InMemoryVehiculoRepo
    private lateinit var repoRuta: InMemoryRutaRepo
    private lateinit var servicioFavorito: FavoritoServicio
    private lateinit var servicioLugar: LugarInteresServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoFavorito = InMemoryFavoritoRepo()
        repoAut = InMemoryAutRepo()
        repoLugar = InMemoryLugarInteresRepo()
        repoVehiculo = InMemoryVehiculoRepo()
        repoRuta = InMemoryRutaRepo()
        servicioFavorito = FavoritoServicio(
            repoFavorito,
            autenticacionRepo = repoAut,
            lugarInteresRepo = repoLugar,
            vehiculoRepo = repoVehiculo,
            rutaRepo = repoRuta
        )
        servicioLugar = LugarInteresServicio(
            repoLugar,
            repoAut,
            geocodificadorRepo = InMemoryGeocodificadorRepo(),
            mapaRepo = InMemoryMapaRepo(),
            favoritoRepo = repoFavorito
        )
    }

    private fun lugar(nombre: String) = LugarInteres(
        nombre = nombre,
        latitud = 39.8667,
        longitud = -0.0833,
        emailUsuario = "ana@uji.es"
    )

    /** Prepara el estado real: los elementos existen y están marcados. */
    private suspend fun marcarFavoritosPrevios() {
        repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")
        repoLugar.lugares[claveLugar("ana@uji.es", "Castillo de Sagunto")] = lugar("Castillo de Sagunto")
        repoLugar.lugares[claveLugar("ana@uji.es", "Plaza Mayor")] = lugar("Plaza Mayor")
        repoVehiculo.vehiculos["1234ABC"] = Vehiculo(
            matricula = "1234ABC",
            marca = "Seat",
            modelo = "León",
            emailUsuario = "ana@uji.es"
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
                emailUsuario = "ana@uji.es"
            )
        )
        repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")
        repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Castillo de Sagunto")
        repoFavorito.marcarFavorito("ana@uji.es", "vehiculo", "1234ABC")
        repoFavorito.marcarFavorito("ana@uji.es", "ruta", "Ir a la playa")
    }

    // ---------- HU29-E01 (Válido: favorito desmarcado con éxito) ----------
    @Test
    fun HU29_E01() {
        runBlocking {
            // GIVEN: sesión activa, los elementos existen, están marcados como
            // favoritos y hay conexión a la BBDD
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            marcarFavoritosPrevios()

            // WHEN: el usuario desmarca un lugar, un vehículo y una ruta
            val lugarOk = servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana")
            val vehiculoOk = servicioFavorito.desmarcarFavorito("vehiculo", "1234ABC")
            val rutaOk = servicioFavorito.desmarcarFavorito("ruta", "Ir a la playa")

            // THEN: los tres desmarcados se confirman
            assertEquals(true, lugarOk)
            assertEquals(true, vehiculoOk)
            assertEquals(true, rutaOk)
            // Estado: la condición de favorito queda retirada (el elemento
            // sale del inicio de la lista)
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "vehiculo", "1234ABC"))
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "ruta", "Ir a la playa"))
            assertEquals(1, repoFavorito.favoritos.size)

            // THEN: al listar los lugares, el desmarcado YA NO ENCABEZA la
            // lista: sigue primero el que sigue siendo favorito
            val lista = servicioLugar.listarLugares()
            assertEquals("Castillo de Sagunto", lista.first().nombre)
            assertEquals(
                listOf("Castillo de Sagunto", "Playa de Burriana", "Plaza Mayor"),
                lista.map { it.nombre }
            )
        }
    }

    // ---------- HU29-E02 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU29_E02() {
        runBlocking {
            // GIVEN: el usuario tiene sesión activa y el elemento es favorito
            // pero se produce un error de conexión con la BBDD
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = false
            marcarFavoritosPrevios()

            // WHEN: se intenta desmarcar sin conexión
            // THEN: NO se desmarca → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: no hubo actualización solo local: la marca sigue en el
            // servidor (evita desincronización)
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(4, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E03 (Inválido: el elemento no es favorito) ----------
    @Test
    fun HU29_E03() {
        runBlocking {
            // GIVEN: el usuario con sesión activa intenta desmarcar un
            // elemento que ya no posee la marca de favorito
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoLugar.lugares[claveLugar("ana@uji.es", "Playa de Burriana")] = lugar("Playa de Burriana")

            // WHEN: se solicita desmarcar un elemento sin la marca
            // THEN: NO se completa → NotFavoriteException
            assertThrows(NotFavoriteException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: inconsistencia informada sin alterar el repositorio
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E04 (Inválido: sin sesión activa) ----------
    @Test
    fun HU29_E04() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoFavorito.conexionDisponible = true
            marcarFavoritosPrevios()

            // WHEN: se intenta retirar la marca de favorito sin autenticar
            // THEN: NO se desmarca → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: ninguna preferencia modificada sin sesión
            assertEquals(4, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E05 (Inválido: el elemento no existe) ----------
    @Test
    fun HU29_E05() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión, pero el elemento que se
            // quiere desmarcar ya no está en la BBDD (fue borrado)
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoVehiculo.vehiculos["1234ABC"] = Vehiculo(
                matricula = "1234ABC",
                marca = "Seat",
                modelo = "León",
                emailUsuario = "ana@uji.es"
            )

            // WHEN: se intenta desmarcar un lugar que no existe
            // THEN: NO se desmarca → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Playa que ya no existe") }
            }
            // WHEN: se intenta desmarcar un vehículo que no existe
            // THEN: NO se desmarca → VehicleNotFoundException
            assertThrows(VehicleNotFoundException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("vehiculo", "0000ABC") }
            }
            // Estado: no se toca ninguna marca por elementos inexistentes
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU29-E06 (Inválido: el elemento es de otra cuenta) ----------
    @Test
    fun HU29_E06() {
        runBlocking {
            // GIVEN: hay sesión activa (ana@uji.es) y conexión, y el
            // elemento existe en la BBDD PERO ES DE OTRA PERSONA
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoLugar.lugares[claveLugar("pedro@uji.es", "Jardín de Pedro")] = LugarInteres(
                nombre = "Jardín de Pedro",
                latitud = 39.8667,
                longitud = -0.0833,
                emailUsuario = "pedro@uji.es"
            )

            // WHEN: ana intenta desmarcar el LUGAR de pedro
            // THEN: la existencia se comprueba sobre SUS DATOS VISIBLES, así
            // que cuenta como inexistente → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking { servicioFavorito.desmarcarFavorito("lugar", "Jardín de Pedro") }
            }
            // Estado: ninguna marca de otra persona se toca desde su cuenta
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }
}
