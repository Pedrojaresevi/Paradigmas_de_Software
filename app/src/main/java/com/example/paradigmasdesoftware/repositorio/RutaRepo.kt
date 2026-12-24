package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.modelo.LugarInteres

/**
 * Contrato de persistencia de rutas (patrón Repository).
 * Permite intercambiar la implementación real (Firebase) por un doble en memoria
 * en las pruebas de aceptación.
 *
 * IMPORTANTE: el cálculo del precio NO es una operación de persistencia, por lo
 * que no vive aquí sino en el servicio de negocio (HU17). Este repositorio solo
 * expone persistencia y consultas de estado reales.
 */
interface RutaRepo {
    /** Consulta: el servicio comprueba la conexión real antes de operar. */
    suspend fun hayConexion(): Boolean

    /** Puntos definidos para el cálculo de la ruta (null si falta alguno). */
    suspend fun consultarOrigen(): LugarInteres?
    suspend fun consultarDestino(): LugarInteres?

    /** Persiste los puntos de la ruta (para guardar la inversión). */
    suspend fun guardarPuntos(origen: LugarInteres, destino: LugarInteres): Boolean

    /** Consulta: estado real de la vía en sentido inverso (ej. sentido único). */
    suspend fun hayRutaInversa(): Boolean
}
