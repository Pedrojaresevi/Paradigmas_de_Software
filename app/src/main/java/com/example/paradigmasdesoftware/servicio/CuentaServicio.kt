package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.excepciones.NotAccountOwnerException
import com.example.paradigmasdesoftware.excepciones.OperationCancelledException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.Usuario
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.CuentaRepo
import com.example.paradigmasdesoftware.repositorio.VehiculoRepo

/**
 * Servicio de negocio de la cuenta de usuario (HU04 y HU05).
 *
 * Recibe los repositorios de los que depende (patrón Repository): comprueba el
 * estado REAL de la sesión a través de [AutenticacionRepo] y la conexión a la
 * BBDD a través de [CuentaRepo] — nunca a través de booleanos del cliente.
 *
 * Recibe además el almacén de los vehículos DEL USUARIO: al eliminar la cuenta
 * hay que borrarlos junto con ella, para que no queden datos huérfanos de una
 * persona que ya no existe (HU04). Cuando la base de la iteración incluya los
 * repositorios de lugares, rutas, favoritos y preferencias, el borrado y el
 * reetiquetado se amplían a ellos (así está ya especificado en la iteración
 * que los acumula).
 */
class CuentaServicio(
    private val cuentaRepo: CuentaRepo,
    private val autenticacionRepo: AutenticacionRepo,
    private val vehiculoRepo: VehiculoRepo
) {
    suspend fun eliminarCuenta(email: String, confirmacion: Boolean): Boolean {
        // 1. HU04-E03: comprobar que existe sesión activa real
        val usuarioActual = autenticacionRepo.obtenerUsuarioActual()
        if (!autenticacionRepo.haySesionActiva() || usuarioActual == null) {
            throw SessionNotActiveException()
        }

        // 2. HU04-E02: comprobar confirmación explícita del usuario
        if (!confirmacion) {
            throw OperationCancelledException()
        }

        // 3. HU04-E04: comprobar propiedad de la cuenta (nadie puede borrar otra cuenta)
        val emailLimpio = email.trim()
        if (!usuarioActual.email.equals(emailLimpio, ignoreCase = true)) {
            throw NotAccountOwnerException()
        }

        // 4. HU04-E01: eliminar la cuenta, solo los vehículos de este usuario y cerrar sesión
        val eliminada = cuentaRepo.eliminarCuenta(emailLimpio)
        if (eliminada) {
            val vehiculosPropios = vehiculoRepo
                .listarVehiculos()
                .filter { it.emailUsuario.equals(emailLimpio, ignoreCase = true) }

            for (vehiculo in vehiculosPropios) {
                vehiculoRepo.eliminarVehiculo(vehiculo)
            }

            autenticacionRepo.cerrarSesion()
        }
        return eliminada
    }

    suspend fun obtenerUsuarioActual(): Usuario? = autenticacionRepo.obtenerUsuarioActual()


    suspend fun modificarDatos(emailActual: String, nuevoEmail: String): Boolean {
        // TODO ATDD: implementar validaciones de sesión, duplicados y llamadas al repo
        // El servicio comprueba internamente sesión y conexión (no como parámetros)
        // Orden: sesión -> PROPIEDAD de la cuenta -> resto de validaciones
        // Nuevo (E06) -> throw NotAccountOwnerException() si emailActual no es
        //             el de autenticacionRepo.obtenerUsuarioActual(): nadie
        //             puede cambiar el correo de otra persona
        // HU05-E01 -> además de cambiar la cuenta, el correo es la LLAVE de
        //             propiedad de los datos, así que hay que:
        //             1) actualizar la identidad de la sesión al correo nuevo
        //                (autenticacionRepo.actualizarEmailSesion), y
        //             2) reetiquetar SOLO sus datos del correo viejo al nuevo:
        //                en esta iteración, vehículos; lugares, rutas
        //                guardadas, favoritos y preferencias por defecto
        //                cuando entren sus repositorios en la base. Si no,
        //                los datos quedan huérfanos y quien se registre con
        //                el correo viejo los heredaría. Los datos de otras
        //                cuentas no se tocan.
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
