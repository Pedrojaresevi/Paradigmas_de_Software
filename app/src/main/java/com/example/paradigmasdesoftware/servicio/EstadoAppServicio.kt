package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.EstadoRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo

/**
 * SUT (System Under Test) de la HU31: mantener el estado inicial de la
 * aplicación (que al volver a abrirla sus contenidos y aspecto sean idénticos
 * a los de la última sesión) y de la HU32: que ese estado se cumpla aunque
 * el cierre de la aplicación haya sido involuntario (p. ej. un corte de luz).
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class EstadoAppServicio(
    private val estadoRepo: EstadoRepo,
    private val autenticacionRepo: AutenticacionRepo = FirebaseAutRepo()
) {
    suspend fun restaurarEstadoApp(): Boolean {
        // TODO ATDD (HU31):
        //   El servicio comprueba internamente las condiciones de restauración
        //   (la sesión NO se valida: no aparece en los escenarios de la HU31)
        //   HU31-E04 -> devolver false sin excepción si !estadoRepo.hayEstadoPrevio()
        //              (primer arranque: se despliega la configuración inicial por defecto)
        //   HU31-E03 -> LocalStorageException (si !estadoRepo.almacenamientoLocalDisponible())
        //   HU31-E02 -> NoConnectionException (si !estadoRepo.hayConexion())
        //   HU31-E01 -> devolver estadoRepo.restaurarEstado()
        throw NotImplementedError("SUT sin implementar todavía")
    }

    suspend fun restaurarSesion(): Boolean {
        // TODO ATDD (HU32):
        //   El servicio comprueba internamente conexión, almacenamiento y estado previo
        //   (la sesión NO se valida como requisito: lo que se restaura ES la sesión)
        //   HU32-E02 -> NoConnectionException (si !estadoRepo.hayConexion())
        //   HU32-E03 -> LocalStorageException (si !estadoRepo.almacenamientoLocalDisponible())
        //   HU32-E04 -> devolver false sin excepción si !estadoRepo.hayEstadoPrevio()
        //              (no hay historial previo: se despliega la configuración por defecto)
        //   HU32-E01 -> devolver autenticacionRepo.restaurarSesion(emailSesion), pasando
        //              el email que quedó guardado en estadoRepo.consultarEstado():
        //              la sesión vuelve a ser DE ESA MISMA PERSONA, no una cualquiera
        throw NotImplementedError("SUT sin implementar todavía")
    }
}
