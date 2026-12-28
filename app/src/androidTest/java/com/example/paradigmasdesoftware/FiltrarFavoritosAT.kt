package com.example.paradigmasdesoftware

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.repositorio.InMemoryFavoritoRepo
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
 * La sesión NO se valida: no aparece en los escenarios de la HU30.
 *
 * ATDD: estos tests deben FALLAR mientras el SUT no esté implementado.
 */
@RunWith(AndroidJUnit4::class)
class FiltrarFavoritosAT {

    private lateinit var repoFavorito: InMemoryFavoritoRepo
    private lateinit var servicioFavorito: FavoritoServicio

    @Before
    fun setUp() {
        // Doble en memoria (patrón Repository): aislado de Firebase
        repoFavorito = InMemoryFavoritoRepo()
        servicioFavorito = FavoritoServicio(repoFavorito)
    }

    // ---------- HU30-E01 (Válido: lista filtrada con los favoritos) ----------
    @Test
    fun HU30_E01() {
        runBlocking {
            // GIVEN: hay conexión a la BBDD y existen elementos marcados como
            // favorito en cada lista consultada
            repoFavorito.conexionDisponible = true
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Playa de Burriana")
            repoFavorito.marcarFavorito("ana@uji.es", "lugar", "Castillo de Sagunto")
            repoFavorito.marcarFavorito("ana@uji.es", "vehiculo", "1234ABC")

            // WHEN: se aplica el filtro por favoritos a la lista de lugares
            val lugares = servicioFavorito.filtrarFavoritos(
                tipo = "lugar",
                idsElementos = listOf("Playa de Burriana", "Castillo de Sagunto", "Plaza Mayor")
            )

            // THEN: se devuelven de forma exclusiva los elementos favoritos
            assertEquals(listOf("Playa de Burriana", "Castillo de Sagunto"), lugares)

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
}
