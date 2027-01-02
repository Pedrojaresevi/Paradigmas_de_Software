package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.InvalidMobilityMethodException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.PlaceNotFoundException
import com.example.paradigmasdesoftware.excepciones.RouteNotAvailableException
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.EnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseEnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.RutaRepo

/**
 * SUT (System Under Test) de la gestión de rutas.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 *
 * Nota: la HU17 (selección del tipo de combustible del vehículo) vive en
 * [VehiculoServicio], porque el combustible es un atributo del vehículo.
 */
class RutaServicio(
    private val rutaRepo: RutaRepo,
    private val lugarInteresRepo: LugarInteresRepo = FirebaseLugarInteresRepo(),
    private val enrutamientoRepo: EnrutamientoRepo = FirebaseEnrutamientoRepo()
) {
    suspend fun establecerVehiculoPorDefecto(vehiculo: Vehiculo?): Boolean {
        // TODO ATDD (HU27):
        //   El servicio valida internamente la selección y la conexión
        //   (la sesión NO se valida: no aparece en los escenarios de la HU27)
        //   HU27-E02 -> InvalidVehicleDataException (si vehiculo == null o matrícula vacía)
        //   HU27-E03 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU27-E01 -> devolver rutaRepo.guardarVehiculoPorDefecto(vehiculo)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    /**
     * Calcula la ruta entre dos lugares de interés con el método de movilidad
     * elegido (HU18, para la HU18a en coche y para la HU18b a pie o en
     * bicicleta).
     *
     * El orden de las comprobaciones es el que exigen los casos de prueba:
     * primero la conexión con la API de enrutamiento, después que origen y
     * destino estén dados de alta, después que el método sea soportado y
     * por último que la ruta sea físicamente realizable; ningún fallo deja
     * estado alterado en el repositorio.
     *
     * La sesión NO se valida porque no aparece en los escenarios de la HU18.
     *
     * Patrones: Facade (fachada de dominio que usa la UI), Repository (la
     * persistencia va contra [LugarInteresRepo] y el cálculo contra
     * [EnrutamientoRepo]) y Proxy (la comprobación de conexión actúa como
     * intermediario antes de delegar).
     *
     * @param origen nombre del lugar de partida (debe estar dado de alta).
     * @param destino nombre del lugar de llegada (debe estar dado de alta).
     * @param metodoMovilidad uno de "coche", "a_pie" o "bicicleta".
     * @return la ruta calculada con su trayecto, distancia y duración.
     * @throws NoConnectionException si no responde la API de enrutamiento (HU18-E05).
     * @throws PlaceNotFoundException si origen o destino no están dados de alta (HU18-E02).
     * @throws InvalidMobilityMethodException si el método no es soportado (HU18-E03).
     * @throws RouteNotAvailableException si el trayecto es irrealizable (HU18-E04).
     */
    suspend fun obtenerRuta(origen: String, destino: String, metodoMovilidad: String): Ruta {
        // HU18-E05: sin comunicación con la API de rutas no se calcula nada
        if (!enrutamientoRepo.hayConexion()) {
            throw NoConnectionException()
        }

        // HU18-E02: ambos puntos deben estar dados de alta en la BBDD
        val lugares = lugarInteresRepo.listarLugares()
        val lugarOrigen = lugares.find { it.nombre == origen } ?: throw PlaceNotFoundException()
        val lugarDestino = lugares.find { it.nombre == destino } ?: throw PlaceNotFoundException()

        // HU18-E03: solo se admiten los métodos soportados por la HU18
        if (metodoMovilidad !in METODOS_MOVILIDAD) {
            throw InvalidMobilityMethodException()
        }

        // HU18-E04/E01: se delega el cálculo; null = trayecto irrealizable
        val ruta = enrutamientoRepo.calcularRuta(lugarOrigen, lugarDestino, metodoMovilidad)
            ?: throw RouteNotAvailableException()

        // HU18-E01: se devuelve la ruta con su trayecto, distancia y duración
        return ruta
    }

    companion object {
        /** Métodos de movilidad soportados por la HU18 (coche y modos activos). */
        private val METODOS_MOVILIDAD = setOf("coche", "a_pie", "bicicleta")
    }
}
