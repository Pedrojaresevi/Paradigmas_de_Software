package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.util.Conectividad
import com.google.firebase.FirebaseApp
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
 * Nota de integración (it-03): alta, listado y conexión están cableados para
 * que el flujo real de la HU11 (y el listado de marcadores de la HU12)
 * funcione; eliminar y modificar siguen en fase roja hasta sus HU (HU09 y
 * HU10), cuyos servicios permanecen sin implementar en esta iteración.
 */
class FirebaseLugarInteresRepo : LugarInteresRepo {

    /**
     * Contexto de la app inicializada por el proveedor de Firebase. Se obtiene
     * de [FirebaseApp] para no cambiar el constructor sin argumentos que ya
     * usan los servicios por defecto.
     */
    private val context: Context
        get() = FirebaseApp.getInstance().applicationContext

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
                throw NoConnectionException(cause = ex)
            }
        }

    override suspend fun listarLugares(): List<LugarInteres> =
        withContext(Dispatchers.IO) {
            try {
                val documentos = FirebaseFirestore.getInstance()
                    .collection(COLECCION_LUGARES)
                    .get()
                    .await()

                documentos.documents.map { documento ->
                    LugarInteres(
                        id = documento.id,
                        nombre = documento.getString("nombre") ?: "",
                        latitud = documento.getDouble("latitud") ?: 0.0,
                        longitud = documento.getDouble("longitud") ?: 0.0,
                        emailUsuario = documento.getString("emailUsuario") ?: "",
                        descripcion = documento.getString("descripcion") ?: ""
                    )
                }
            } catch (ex: Exception) {
                // Sin comunicación con Firestore no se recuperan los lugares.
                throw NoConnectionException(cause = ex)
            }
        }

    override suspend fun hayConexion(): Boolean =
        withContext(Dispatchers.IO) {
            // La red es un estado del dispositivo, no del proveedor de datos.
            Conectividad.hayConexion(context)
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
