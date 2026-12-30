package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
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
 * Pruebas de aceptación de la HU26 (marcar como favorito cada elemento de la
 * aplicación: lugares de interés, vehículos y rutas, para que aparezcan los
 * primeros cuando se listan). Usan dobles en memoria (InMemoryFavoritoRepo e
 * InMemoryAutRepo): se ejecutan de forma aislada de Firebase (patrón
 * Repository). El GIVEN prepara el estado real (sesión, conexión y el
 * elemento existente en la BBDD) y el THEN verifica que el elemento queda
 * marcado como favorito o que un error impide guardar la preferencia.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class MarcarFavoritoAT {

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

    /** Los tres tipos de elemento existen realmente en la BBDD (GIVEN de la HU26). */
    private suspend fun registrarElementos() {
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
    }

    // ---------- HU26-E01 (Válido: elemento marcado como favorito) ----------
    @Test
    fun HU26_E01() {
        runBlocking {
            // GIVEN: sesión activa, los elementos existen en la BBDD y la
            // conexión funciona correctamente
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            registrarElementos()
            // ...y un lugar ya marcado con anterioridad (más antiguo)
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Castillo de Sagunto")

            // WHEN: el usuario marca como favorito un lugar, un vehículo y una ruta
            val lugarOk = servicioFavorito.marcarFavorito("lugar", "Playa de Burriana")
            val vehiculoOk = servicioFavorito.marcarFavorito("vehiculo", "1234ABC")
            val rutaOk = servicioFavorito.marcarFavorito("ruta", "Ir a la playa")

            // THEN: los tres marcados se confirman
            assertEquals(true, lugarOk)
            assertEquals(true, vehiculoOk)
            assertEquals(true, rutaOk)
            // Estado: los tres quedan registrados como favoritos para ser
            // posicionados al inicio de los listados
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "vehiculo", "1234ABC"))
            assertEquals(true, repoFavorito.esFavorito("ana@uji.es", "ruta", "Ir a la playa"))

            // THEN: al listar los lugares, LOS FAVORITOS SALEN PRIMERO y, entre
            // ellos, EL MÁS RECIENTE (el recién marcado) antes que el antiguo
            val lista = servicioLugar.listarLugares()
            assertEquals(
                listOf("Playa de Burriana", "Castillo de Sagunto", "Plaza Mayor"),
                lista.map { it.nombre }
            )
        }
    }

    // ---------- HU26-E02 (Inválido: sin conexión con la BBDD) ----------
    @Test
    fun HU26_E02() {
        runBlocking {
            // GIVEN: el elemento existe y la sesión está activa pero no se
            // logra conectar con la base de datos
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = false
            registrarElementos()

            // WHEN: se intenta marcar el elemento como favorito sin conexión
            // THEN: NO se guarda → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: la preferencia no se actualizó en el servidor
            assertEquals(false, repoFavorito.esFavorito("ana@uji.es", "lugar", "Playa de Burriana"))
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU26-E03 (Inválido: sin sesión activa) ----------
    @Test
    fun HU26_E03() {
        runBlocking {
            // GIVEN: no hay sesión activa en la aplicación
            repoAut.sesionActiva = false
            repoFavorito.conexionDisponible = true
            registrarElementos()

            // WHEN: se intenta ejecutar la acción de marcar como favorito
            // THEN: NO se guarda → SessionNotActiveException
            assertThrows(SessionNotActiveException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Playa de Burriana") }
            }
            // Estado: ningún elemento queda marcado sin autenticar
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU26-E04 (Inválido: el elemento no existe) ----------
    @Test
    fun HU26_E04() {
        runBlocking {
            // GIVEN: hay sesión activa y conexión, pero el elemento que se
            // quiere marcar ya no está en la BBDD (fue borrado)
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            registrarElementos()

            // WHEN: se intenta marcar un lugar que no existe
            // THEN: NO se guarda → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Playa que ya no existe") }
            }
            // WHEN: se intenta marcar un vehículo que no existe
            // THEN: NO se guarda → VehicleNotFoundException
            assertThrows(VehicleNotFoundException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("vehiculo", "0000ABC") }
            }
            // Estado: no se crean marcas huérfanas de cosas inexistentes
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }

    // ---------- HU26-E05 (Inválido: el elemento es de otra cuenta) ----------
    @Test
    fun HU26_E05() {
        runBlocking {
            // GIVEN: hay sesión activa (ana@uji.es) y conexión, y los tres
            // tipos de elemento existen en la BBDD PERO SON DE OTRA PERSONA
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoLugar.lugares[claveLugar("pedro@uji.es", "Jardín de Pedro")] = LugarInteres(
                nombre = "Jardín de Pedro",
                latitud = 39.8667,
                longitud = -0.0833,
                emailUsuario = "pedro@uji.es"
            )
            repoVehiculo.vehiculos["5555XYZ"] = Vehiculo(
                matricula = "5555XYZ",
                marca = "Renault",
                modelo = "Clio",
                emailUsuario = "pedro@uji.es"
            )
            repoRuta.guardarRuta(
                RutaGuardada(
                    nombre = "Ruta de Pedro",
                    ruta = Ruta(
                        origen = "Bilbao",
                        destino = "Bilbao",
                        metodoMovilidad = "coche",
                        distanciaKm = 5.0,
                        duracionMinutos = 10.0
                    ),
                    emailUsuario = "pedro@uji.es"
                )
            )

            // WHEN: ana intenta marcar como favorito el LUGAR de pedro
            // THEN: la existencia se comprueba sobre SUS DATOS VISIBLES, así
            // que cuenta como inexistente → PlaceNotFoundException
            assertThrows(PlaceNotFoundException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("lugar", "Jardín de Pedro") }
            }
            // WHEN: ana intenta marcar el VEHÍCULO de pedro
            // THEN: NO se guarda → VehicleNotFoundException
            assertThrows(VehicleNotFoundException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("vehiculo", "5555XYZ") }
            }
            // WHEN: ana intenta marcar la RUTA de pedro
            // THEN: NO se guarda → RouteNotAvailableException
            assertThrows(RouteNotAvailableException::class.java) {
                runBlocking { servicioFavorito.marcarFavorito("ruta", "Ruta de Pedro") }
            }
            // Estado: nada de otra persona queda marcado desde su cuenta
            assertEquals(0, repoFavorito.favoritos.size)
        }
    }
}
