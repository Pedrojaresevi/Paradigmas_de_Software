package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Implementación real contra Firebase Firestore (patrón Adapter).
 *
 * Colección "lugares": cada documento guarda los campos del lugar de interés
 * con el email del propietario (aislamiento por usuario). Ningún AT usa esta
 * clase: las pruebas de aceptación trabajan con dobles en memoria.
 *
 * ATDD: darAltaLugar (HU06/HU07) está cableado para que el flujo real de la
 * app funcione; el resto de operaciones sigue en fase roja hasta sus HU.
 */
class FirebaseLugarInteresRepo : LugarInteresRepo {

    override suspend fun darAltaLugar(lugar: LugarInteres): Boolean =
        withContext(Dispatchers.IO) {
            try {
                FirebaseFirestore.getInstance()
                    .collection(COLECCION_LUGARES)
                    .add(
                        mapOf(
                            "nombre" to lugar.nombre,
                            "latitud" to lugar.latitud,
                            "longitud" to lugar.longitud,
                            "emailUsuario" to lugar.emailUsuario,
                            "descripcion" to lugar.descripcion
                        )
                    )
                    .await()
                true
            } catch (ex: Exception) {
                // Sin comunicación con Firestore no hay alta: el estado del
                // repositorio queda intacto y se informa del fallo real.
                throw NoConnectionException()
            }
        }

    override suspend fun listarLugares(): List<LugarInteres> {
        // TODO ATDD (HU08): implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        // TODO ATDD (HU08): implementar comprobando la conectividad en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun eliminarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU09): implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun modificarLugar(lugar: LugarInteres): Boolean {
        // TODO ATDD (HU10): implementar con Firebase Firestore en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    private companion object {
        const val COLECCION_LUGARES = "lugares"
    }
}

