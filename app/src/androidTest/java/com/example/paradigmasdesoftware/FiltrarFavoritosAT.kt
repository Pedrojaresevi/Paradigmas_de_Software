package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.repositorio.InMemoryAutRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryRutaRepo
import com.example.paradigmasdesoftware.repositorio.InMemoryVehiculoRepo
import com.example.paradigmasdesoftware.servicio.FavoritoServicio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas de aceptación de la HU30 (filtrar las listas — lugares, vehículos
 * y rutas — para mostrar únicamente los elementos marcados como favoritos).
 * Usan dobles en memoria (InMemoryFavoritoRepo): se ejecutan de forma
 * aislada de Firebase (patrón Repository). El GIVEN prepara el estado real
 * (conexión, la lista consultada y los favoritos marcados) y el THEN
 * verifica la lista filtrada con los favoritos exclusivos o que un error
 * impide el filtrado.
 *
 * La sesión NO se valida: no aparece en los escenarios de la HU30. Sí se
 * prepara la identidad, porque los favoritos son de un USUARIO concreto y
 * solo se devuelven los suyos.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class FiltrarFavoritosAT {

    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var repoAut: InMemoryAutRepo
    private lateinit var servicioFavorito: FavoritoServicio

    @Before
    fun setUp() {
        // Dobles en memoria (patrón Repository): aislados de Firebase
        repoFavorito = InMemoryFavoritoRepo()
        repoAut = InMemoryAutRepo()
        servicioFavorito = FavoritoServicio(
            repoFavorito,
            autenticacionRepo = repoAut,
            lugarInteresRepo = InMemoryLugarInteresRepo(),
            vehiculoRepo = InMemoryVehiculoRepo(),
            rutaRepo = InMemoryRutaRepo()
        )
    }

    // ---------- HU30-E01 (Válido: lista filtrada con los favoritos) ----------
    @Test
    fun HU30_E01() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD y existen elementos marcados como
            // favorito en cada lista consultada (el castillo antes que la
            // playa: así la playa queda como la más reciente)
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Castillo de Sagunto")
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")
            repoFavorito.marcarFavorito("ana@uji.es", "vehiculo", "1234ABC")

            // WHEN: se aplica el filtro por favoritos a la lista de lugares
            // (por defecto, del favorito más reciente al más antiguo)
            val lugares = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Castillo de Sagunto", "Playa de Burriana", "Plaza Mayor")
            )

            // THEN: se devuelven de forma exclusiva los elementos favoritos,
            // con lo último marcado por delante
            assertEquals(listOf("Playa de Burriana", "Castillo de Sagunto"), lugares)

            // WHEN: se pide el orden ALFABÉTICO
            val lugaresAlfabeticos = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Castillo de Sagunto", "Playa de Burriana", "Plaza Mayor"),
                orden = "alfabetico"
            )

            // THEN: los mismos favoritos, pero de la A a la Z
            assertEquals(listOf("Castillo de Sagunto", "Playa de Burriana"), lugaresAlfabeticos)

            // WHEN: se pide conservar el orden ORIGINAL de la lista recibida
            val lugaresOriginales = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Castillo de Sagunto", "Playa de Burriana", "Plaza Mayor"),
                orden = "original"
            )

            // THEN: los favoritos en el orden en que llegaron
            assertEquals(listOf("Castillo de Sagunto", "Playa de Burriana"), lugaresOriginales)

            // WHEN: se aplica el filtro a la lista de vehículos
            val vehiculos = servicioFavorito.filtrarFavoritos(
                tipo = "vehiculo",
                idsElementos = listOf("1234ABC", "5678DEF")
            )

            // THEN: solo el favorito
            assertEquals(listOf("1234ABC"), vehiculos)

            // WHEN: se aplica el filtro a una lista de rutas (sin favoritos de
            // ese tipo; los favoritos no se mezclan entre tipos)
            val rutas = servicioFavorito.filtrarFavoritos(
                tipo = "ruta",
                idsElementos = listOf("Ir a la playa")
            )

            // THEN: sin resultados de otros tipos
            assertTrue(rutas.isEmpty())
        }
    }

    // ---------- HU30-E02 (Válido: ningún favorito en la lista) ----------
    @Test
    fun HU30_E02() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD pero la lista no contiene ningún
            // elemento marcado como favorito
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true

            // WHEN: se aplica el filtro por favoritos a la lista
            val filtrada = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Playa de Burriana", "Plaza Mayor")
            )

            // THEN: búsqueda vacía manejada sin fallos (lista vacía)
            assertTrue(filtrada.isEmpty())
        }
    }

    // ---------- HU30-E03 (Inválido: pérdida de conexión con la BBDD) ----------
    @Test
    fun HU30_E03() {
        runBlocking {
            // GIVEN: se solicita el filtrado por favoritos pero ocurre una
            // pérdida de conexión con la base de datos
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = false
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")

            // WHEN: se intenta filtrar sin conexión
            // THEN: NO se filtra → NoConnectionException
            assertThrows(NoConnectionException::class.java) {
                runBlocking {
                    servicioFavorito.filtrarFavoritos(
                        tipo = "lugar",
                        idsElementos = listOf("Playa de Burriana", "Plaza Mayor")
                    )
                }
            }
        }
    }

    // ---------- HU30-E04 (Válido: los favoritos de otra persona no salen) ----------
    @Test
    fun HU30_E04() {
        runBlocking {
            // GIVEN: hay conexión; ana tiene SUS favoritos y pedro tiene los
            // SUYOS marcados en la misma BBDD
            repoAut.sesionActiva = true
            repoFavorito.conexionDisponible = true
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")
            repoFavorito.marcarFavorito("pedro@uji.es", "lugar", "Castillo de Sagunto")
            repoFavorito.marcarFavorito("pedro@uji.es", "lugar", "Plaza Mayor")

            // WHEN: ana filtra su lista de lugares por favoritos (la lista
            // recibida contiene también los de pedro)
            val lugares = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Playa de Burriana", "Castillo de Sagunto", "Plaza Mayor")
            )

            // THEN: solo SALEN LOS SUYOS: los favoritos de otra persona no se
            // cuelan en su listado aunque estén marcados en la misma BBDD
            assertEquals(listOf("Playa de Burriana"), lugares)
        }
    }
}
