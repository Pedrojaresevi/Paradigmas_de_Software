package com.example.paradigmasdesoftware.servicio

import com.example.paradigmasdesoftware.repositorio.EstadoRepo

/**
 * SUT (System Under Test) de la HU31: mantener el estado inicial de la
 * aplicación (que al volver a abrirla sus contenidos y aspecto sean idénticos
 * a los de la última sesión).
 * Contiene la lógica de negocio (validaciones); el repositorio solo persiste.
 *
 * ATDD: implementación mínima SIN lógica para que las pruebas de aceptación fallen.
 */
class EstadoAppServicio(
    private val estadoRepo: EstadoRepo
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
}
