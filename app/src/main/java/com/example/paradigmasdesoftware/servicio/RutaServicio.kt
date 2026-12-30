package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.modelo.Calorias
import com.example.paradigmasdesoftware.modelo.CosteCombustible
import com.example.paradigmasdesoftware.modelo.Ruta
import com.example.paradigmasdesoftware.modelo.RutaGuardada
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.EnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseEnrutamientoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.FirebasePrecioCombustibleRepo
import com.example.paradigmasdesoftware.repositorio.LugarInteresRepo
import com.example.paradigmasdesoftware.repositorio.PrecioCombustibleRepo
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
    private val enrutamientoRepo: EnrutamientoRepo = FirebaseEnrutamientoRepo(),
    private val autenticacionRepo: AutenticacionRepo = FirebaseAutRepo(),
    private val precioCombustibleRepo: PrecioCombustibleRepo = FirebasePrecioCombustibleRepo(),
    private val favoritoRepo: FavoritoRepo = FirebaseFavoritoRepo()
) {
    suspend fun establecerVehiculoPorDefecto(
        vehiculo: Vehiculo?,
        modoMovilidad: String? = null
    ): Boolean {
        // TODO ATDD (HU27):
        //   El servicio valida internamente la selección y la conexión
        //   (la sesión NO se valida: no aparece en los escenarios de la HU27)
        //   La preferencia es un VEHÍCULO (matrícula) O un MODO DE TRANSPORTE
        //   suelto ("coche", "a_pie", "bicicleta"): HU27 pide "vehículo/modo"
        //   HU27-E02 -> InvalidVehicleDataException (si no hay ni vehículo ni
        //               modo, o si el vehículo tiene la matrícula vacía)
        //   HU27-E03 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU27-E01 -> devolver rutaRepo.guardarVehiculoPorDefecto(emailUsuario, vehiculo)
        //               o rutaRepo.guardarModoMovilidadPorDefecto(emailUsuario, modoMovilidad),
        //               donde emailUsuario es el de
        //               autenticacionRepo.obtenerUsuarioActual(): la
        //               preferencia es SUYA y ninguna otra cuenta la hereda
        //   La preferencia se aplica SOLA en los futuros cálculos: si
        //   obtenerRuta no recibe método, se usa la guardada aquí por ese
        //   mismo usuario
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun establecerTipoRutaPorDefecto(tipo: String): Boolean {
        // TODO ATDD (HU28):
        //   El servicio valida internamente la selección y la conexión
        //   (la sesión NO se valida: no aparece en los escenarios de la HU28)
        //   Tipos soportados: "rapida", "corta", "economica"
        //   HU28-E02 -> InvalidRouteDataException (si el tipo no está soportado)
        //   HU28-E03 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU28-E01 -> devolver rutaRepo.guardarTipoRutaPorDefecto(emailUsuario, tipo),
        //               con el email de autenticacionRepo.obtenerUsuarioActual():
        //               el criterio por defecto es de UNA sola cuenta
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun obtenerTipoRutaPorDefecto(): String? {
        // TODO ATDD (HU28):
        //   Preferencia que se aplica por defecto en nuevas búsquedas de ruta;
        //   en fase verde se delega en
        //   rutaRepo.consultarTipoRutaPorDefecto(email del usuario actual)
        //   y la usan obtenerRutaOptimizada / obtenerRutaEconomica (HU21)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun obtenerRuta(origen: String, destino: String, metodoMovilidad: String? = null): Ruta {
        // TODO ATDD (HU18):
        //   El servicio comprueba internamente conexión, lugares y método de movilidad
        //   Métodos soportados: "coche", "a_pie", "bicicleta"
        //   Si metodoMovilidad es null se aplica la preferencia GUARDADA POR
        //   ESTE USUARIO en la HU27 (vehículo -> "coche", o el modo
        //   "coche"/"a_pie"/"bicicleta" que él eligió; la de otra cuenta no
        //   se consulta nunca)
        //   HU18-E05 -> NoConnectionException (si !enrutamientoRepo.hayConexion())
        //   HU18-E02 -> PlaceNotFoundException (si origen o destino no están dados de alta
        //               en lugarInteresRepo.listarLugares())
        //   HU18-E03 -> InvalidMobilityMethodException (si metodoMovilidad no es soportado)
        //   HU18-E04 -> RouteNotAvailableException (si enrutamientoRepo.calcularRuta(...) es null)
        //   HU18-E01 -> devolver la ruta calculada (trayecto, trazado, distancia y duración)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun obtenerRutaOptimizada(
        origen: String,
        destino: String,
        metodoMovilidad: String,
        criterio: String? = null
    ): Ruta {
        // TODO ATDD (HU21a):
        //   El servicio valida internamente sesión, puntos y disponibilidad de la API
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU21)
        //   Orden: sesión -> datos -> API
        //   Si criterio es null se aplica el tipo de ruta por defecto de la
        //   HU28 GUARDADO POR ESTE USUARIO ("rapida" o "corta"; "economica"
        //   se resuelve con HU21b; el criterio de otra cuenta no se usa)
        //   HU21a-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU21a-E03 -> PlaceNotFoundException (si origen o destino no están dados de alta
        //               en lugarInteresRepo.listarLugares())
        //   HU21a-E02 -> MapServiceUnavailableException (si !enrutamientoRepo.hayConexion())
        //   HU21a-E01 -> devolver enrutamientoRepo.calcularRutaOptimizada(...,
        //               criterio) con el trayecto optimizado según el criterio
        //               elegido ("rapida" -> menor duración, "corta" -> menor
        //               distancia); RouteNotAvailableException si es null
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun obtenerRutaEconomica(
        origen: String,
        destino: String,
        metodoMovilidad: String,
        consumoMedioL100km: Double
    ): Ruta {
        // TODO ATDD (HU21b):
        //   El servicio valida internamente sesión, puntos y disponibilidad de la API
        //   (la sesión SÍ se valida: aparece en los escenarios de la HU21)
        //   Orden: sesión -> datos -> API
        //   HU21b-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU21b-E03 -> PlaceNotFoundException (si origen o destino no están dados de alta
        //               en lugarInteresRepo.listarLugares())
        //   HU21b-E02 -> MapServiceUnavailableException (si !enrutamientoRepo.hayConexion())
        //   HU21b-E01 -> calcular el coste de cada alternativa de
        //               enrutamientoRepo.calcularRutasAlternativas(...) con la
        //               fórmula de la HU19 (distancia x consumoMedio x precio de
        //               precioCombustibleRepo.consultarPrecioCombustible()) y
        //               devolver la de menor coste;
        //               RouteNotAvailableException si no hay alternativas;
        //               FuelPriceNotAvailableException si el precio no responde
        //               (ver HU19-E02)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun calcularCosteCombustible(
        vehiculo: Vehiculo?,
        ruta: Ruta?,
        consumoMedioL100km: Double
    ): CosteCombustible {
        // TODO ATDD (HU19):
        //   El servicio valida internamente sesión, datos y API de precios
        //   HU19-E04 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU19-E03 -> InvalidVehicleDataException (si vehiculo == null o matrícula vacía)
        //   HU19-E03 -> InvalidRouteDataException (si ruta == null, distanciaKm <= 0
        //               o consumoMedioL100km <= 0)
        //   HU19-E02 -> FuelPriceNotAvailableException (si consultarPrecioCombustible() == null)
        //   HU19-E01 -> litros = distanciaKm * consumoMedioL100km / 100
        //               coste = litros * precioPorLitro
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun calcularCalorias(ruta: Ruta?): Calorias? {
        // TODO ATDD (HU20):
        //   El servicio valida internamente conexión, datos y método de movilidad
        //   (la sesión NO se valida: no aparece en los escenarios de la HU20)
        //   HU20-E04 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU20-E03 -> InvalidRouteDataException (si ruta == null o distanciaKm <= 0)
        //   HU20-E02 -> devolver null si ruta.metodoMovilidad no es "a_pie" ni "bicicleta"
        //               (método a motor: no aplica la métrica de esfuerzo)
        //   HU20-E01 -> kcal = distanciaKm * factor ("a_pie": 55.0, "bicicleta": 28.0)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun guardarRuta(nombre: String, ruta: Ruta?): Boolean {
        // TODO ATDD (HU22):
        //   El servicio valida internamente conexión, ruta y nombre
        //   (la sesión NO se valida: no aparece en los escenarios de la HU22)
        //   HU22-E04 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU22-E03 -> RouteNotAvailableException (si ruta == null o distanciaKm <= 0)
        //   HU22-E02 -> InvalidRouteDataException (si nombre está vacío)
        //   HU22-E01 -> rutaRepo.guardarRuta(RutaGuardada(nombre, ruta,
        //               emailUsuario)), con el email de
        //               autenticacionRepo.obtenerUsuarioActual(): la ruta
        //               queda como SUYA y solo aparece en SU historial.
        //               Sin sesión activa el email queda vacío (la HU22 no
        //               exige sesión, y una ruta sin dueño no se lista)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarRutasGuardadas(): List<RutaGuardada> {
        // TODO ATDD (HU23):
        //   El servicio comprueba internamente la conexión con la BBDD
        //   (la sesión NO se valida: no aparece en los escenarios de la HU23)
        //   HU23-E03 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU23-E01/E02 -> devolver SOLO las rutas del usuario actual (las
        //                   de otra persona no aparecen en su perfil), con
        //                   sus favoritas primero y la más reciente en
        //                   cabeza (HU26)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun eliminarRuta(nombre: String): Boolean {
        // TODO ATDD (HU24):
        //   El servicio valida internamente sesión, conexión y PROPIEDAD
        //   HU24-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU24-E02 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU24-E04 -> NotAccountOwnerException: si el usuario NO tiene una
        //               ruta con ese nombre pero SÍ existe una homónima
        //               PERTENECIENTE A OTRA PERSONA. OJO: no basta llamar
        //               a rutaRepo.eliminarRuta(emailActual, nombre): eso
        //               devolvería false y no se distinguiría de "no existe".
        //               El servicio comprueba ANTES en
        //               rutaRepo.consultarRutasGuardadas() si hay una ruta
        //               homónima con emailUsuario != el de
        //               autenticacionRepo.obtenerUsuarioActual(): si la hay
        //               y no es suya, es de otra persona →
        //               NotAccountOwnerException. (Si él también tiene una
        //               homónima, sí es suya → E01: se elimina SOLO la suya)
        //   HU24-E01 -> devolver rutaRepo.eliminarRuta(emailActual, nombre)
        //               con el email de obtenerUsuarioActual(): solo borra
        //               las RUTAS PROPIAS (una homónima ajena sobrevive)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun consultarRuta(nombre: String): RutaGuardada? {
        // TODO ATDD (HU25):
        //   El servicio valida internamente sesión, conexión y PROPIEDAD
        //   HU25-E03 -> SessionNotActiveException (si !autenticacionRepo.haySesionActiva())
        //   HU25-E02 -> NoConnectionException (si !rutaRepo.hayConexion())
        //   HU25-E04 -> NotAccountOwnerException: misma comprobación que
        //               HU24 (consultarRutasGuardadas() filtrando por nombre
        //               y emailUsuario ajeno). Un null de
        //               rutaRepo.consultarRuta(emailActual, nombre) NO
        //               basta: no distingue "no existe" de "es de otra
        //               persona" → habría que mirar el listado completo.
        //               (Si él también tiene una homónima, sí es suya → E01:
        //               se devuelve la SUYA)
        //   HU25-E01 -> devolver rutaRepo.consultarRuta(emailActual, nombre)
        //               con su trazado y métricas (trazado, distancia y
        //               duración; el coste se calcula con la HU19) o null si
        //               el usuario no la tiene
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
