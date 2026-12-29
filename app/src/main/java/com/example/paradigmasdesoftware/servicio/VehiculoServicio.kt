package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.FavoritoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseFavoritoRepo
import com.example.paradigmasdesoftware.repositorio.VehiculoRepo

/**
 * SUT (System Under Test) de las HU13–HU16: gestión de vehículos.
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * Recibe los repositorios de los que depende (patrón Repository): comprueba el
 * estado REAL de la sesión a través de [AutenticacionRepo] y la conexión a la
 * BBDD a través de [VehiculoRepo] — nunca a través de booleanos del cliente.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class VehiculoServicio(
    private val vehiculoRepo: VehiculoRepo,
    private val autenticacionRepo: AutenticacionRepo,
    private val favoritoRepo: FavoritoRepo = FirebaseFavoritoRepo()
) {
    suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio valida internamente los atributos del vehículo, la sesión
        //   y la conexión (nunca se reciben como booleanos de control)
        //   HU13-E04 → SessionNotActiveException
        //   HU13-E03 → InvalidVehicleDataException
        //   HU13-E05 → NotAccountOwnerException (si vehiculo.emailUsuario != email
        //               de autenticacionRepo.obtenerUsuarioActual(): nadie puede
        //               dar de alta un vehículo A NOMBRE DE OTRA PERSONA)
        //   HU13-E02 → NoConnectionException
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun listarVehiculos(): List<Vehiculo> {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio comprueba internamente la conexión a la BBDD
        //   HU14-E03 → NoConnectionException
        //   Además: solo los vehículos del usuario actual, con sus favoritos
        //   primero y el más reciente de ellos en cabeza (HU26)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio comprueba internamente sesión, conexión y PROPIEDAD
        //   HU15-E03 → SessionNotActiveException
        //   HU15-E02 → NoConnectionException
        //   HU15-E04 → NotAccountOwnerException (si vehiculo.emailUsuario !=
        //               el email de autenticacionRepo.obtenerUsuarioActual():
        //               nadie puede borrar un vehículo de OTRA PERSONA)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar en mini-iteraciones durante la iteración 1
        //   El servicio valida internamente los atributos del vehículo, la
        //   conexión y la PROPIEDAD
        //   HU16-E02 → InvalidVehicleDataException
        //   HU16-E03 → NoConnectionException
        //   HU16-E04 → NotAccountOwnerException (si vehiculo.emailUsuario !=
        //               el email de autenticacionRepo.obtenerUsuarioActual():
        //               nadie puede modificar un vehículo de OTRA PERSONA)
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun guardarTipoCombustible(vehiculo: Vehiculo, tipoCombustible: String): Boolean {
        // TODO ATDD (HU17):
        //   El servicio valida internamente conexión, vehículo y tipo de combustible
        //   (la sesión NO se valida: no aparece en los escenarios de la HU17)
        //   HU17-E04 → NoConnectionException (si !vehiculoRepo.hayConexion())
        //   HU17-E03 → VehicleNotFoundException (si !vehiculoRepo.existeVehiculo(vehiculo.matricula))
        //   HU17-E02 → InvalidFuelTypeException (si tipoCombustible vacío o no soportado)
        //   HU17-E01 → devolver vehiculoRepo.guardarTipoCombustible(vehiculo, tipoCombustible)
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
