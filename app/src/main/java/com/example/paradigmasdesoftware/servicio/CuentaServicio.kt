package com.example.paradigmasdesoftware.servicio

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
        // TODO ATDD: implementar lógica
        // El servicio comprueba internamente el estado real de la sesión
        // Orden: sesión -> confirmación -> PROPIEDAD de la cuenta
        // HU04-E02 -> throw OperationCancelledException()
        // HU04-E03 -> throw SessionNotActiveException()
        // Nuevo (E04) -> throw NotAccountOwnerException() si el email no es
        //             el de autenticacionRepo.obtenerUsuarioActual(): nadie
        //             puede borrar la cuenta de otra persona
        // HU04-E01 -> eliminar la cuenta Y todos sus datos asociados:
        //             en esta iteración, cuenta y vehículos; lugares, rutas
        //             guardadas, favoritos y preferencias por defecto cuando
        //             entren sus repositorios en la base. SOLO los datos de
        //             ESTE email: los de cualquier otra persona permanecen
        //             intactos (una implementación que borrara todo lo que
        //             hay en la BBDD no valdría) y, al terminar, CERRAR LA
        //             SESIÓN ACTIVA (HU04-E01 Then del PDF: "junto con todos
        //             sus datos asociados, cierra la sesión activa")
        //             -> autenticacionRepo.cerrarSesion()
        throw NotImplementedError("SUT sin implementar todavía")
    }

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
