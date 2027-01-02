package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.util.Conectividad
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Implementación real contra Firebase Firestore (patrón Adapter + Repository).
 *
 * Colección "lugares": cada documento guarda los campos del lugar de interés
 * con el email del propietario (aislamiento por usuario). Ningún AT usa esta
 * clase: las pruebas de aceptación trabajan con dobles en memoria.
 *
 * Usa [Conectividad] (Adapter) para comprobar red real y acota los `await()`
 * de escritura con [TIMEOUT_ESCRITURA_MS] para evitar bloqueos indefinidos si
 * el emulador retiene el stream gRPC mientras Firestore persiste en caché local.
 */
class FirebaseLugarInteresRepo(
    private val context: Context? = null
) : LugarInteresRepo {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    override suspend fun hayConexion(): Boolean =
        context?.let { Conectividad.hayConexion(it) } ?: true

    override suspend fun darAltaLugar(lugar: LugarInteres): Boolean =
        withContext(Dispatchers.IO) {
            if (!hayConexion()) throw NoConnectionException()
            try {
                val datos = mapOf(
                    "nombre" to lugar.nombre,
                    "latitud" to lugar.latitud,
                    "longitud" to lugar.longitud,
                    "emailUsuario" to lugar.emailUsuario,
                    "descripcion" to lugar.descripcion
                )
                val docRef = db.collection(COLECCION_LUGARES).document()
                val tarea = docRef.set(datos)
                // Si el servidor responde rápido (<5s) esperamos confirmación;
                // si el stream gRPC del emulador tarda, Firestore ya ha guardado
                // la operación en caché local y la sincroniza en segundo plano.
                withTimeoutOrNull(TIMEOUT_ESCRITURA_MS) { tarea.await() }
                true
            } catch (ex: FirebaseFirestoreException) {
                throw NoConnectionException()
            } catch (ex: Exception) {
                throw NoConnectionException()
            }
        }

    override suspend fun listarLugares(): List<LugarInteres> =
        withContext(Dispatchers.IO) {
            if (!hayConexion()) throw NoConnectionException()
            try {
                val emailActual = FirebaseAuth.getInstance().currentUser?.email
                val consulta = if (!emailActual.isNullOrBlank()) {
                    db.collection(COLECCION_LUGARES)
                        .whereEqualTo("emailUsuario", emailActual)
                } else {
                    db.collection(COLECCION_LUGARES)
                }
                val snapshot = withTimeoutOrNull(TIMEOUT_LECTURA_MS) {
                    consulta.get().await()
                } ?: throw NoConnectionException()

                snapshot.documents.mapNotNull { doc ->
                    val nombre = doc.getString("nombre") ?: return@mapNotNull null
                    val latitud = doc.getDouble("latitud") ?: 0.0
                    val longitud = doc.getDouble("longitud") ?: 0.0
                    val emailUsuario = doc.getString("emailUsuario") ?: ""
                    val descripcion = doc.getString("descripcion") ?: ""
                    LugarInteres(
                        nombre = nombre,
                        latitud = latitud,
                        longitud = longitud,
                        emailUsuario = emailUsuario,
                        descripcion = descripcion
                    )
                }
            } catch (ex: NoConnectionException) {
                throw ex
            } catch (ex: Exception) {
                throw NoConnectionException()
            }
        }

    override suspend fun eliminarLugar(lugar: LugarInteres): Boolean =
        withContext(Dispatchers.IO) {
            if (!hayConexion()) throw NoConnectionException()
            try {
                val consulta = construirConsultaLugar(lugar.nombre, lugar.emailUsuario)
                val snapshot = withTimeoutOrNull(TIMEOUT_LECTURA_MS) {
                    consulta.get().await()
                } ?: throw NoConnectionException()

                if (snapshot.isEmpty) return@withContext false

                val batch = db.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }
                val tarea = batch.commit()
                withTimeoutOrNull(TIMEOUT_ESCRITURA_MS) { tarea.await() }
                true
            } catch (ex: NoConnectionException) {
                throw ex
            } catch (ex: Exception) {
                throw NoConnectionException()
            }
        }

    override suspend fun modificarLugar(lugar: LugarInteres): Boolean =
        withContext(Dispatchers.IO) {
            if (!hayConexion()) throw NoConnectionException()
            try {
                val consulta = construirConsultaLugar(lugar.nombre, lugar.emailUsuario)
                val snapshot = withTimeoutOrNull(TIMEOUT_LECTURA_MS) {
                    consulta.get().await()
                } ?: throw NoConnectionException()

                if (snapshot.isEmpty) return@withContext false

                val nuevosDatos = mapOf(
                    "nombre" to lugar.nombre,
                    "latitud" to lugar.latitud,
                    "longitud" to lugar.longitud,
                    "emailUsuario" to lugar.emailUsuario,
                    "descripcion" to lugar.descripcion
                )
                val batch = db.batch()
                snapshot.documents.forEach { batch.update(it.reference, nuevosDatos) }
                val tarea = batch.commit()
                withTimeoutOrNull(TIMEOUT_ESCRITURA_MS) { tarea.await() }
                true
            } catch (ex: NoConnectionException) {
                throw ex
            } catch (ex: Exception) {
                throw NoConnectionException()
            }
        }

    private fun construirConsultaLugar(nombre: String, emailUsuario: String) =
        if (emailUsuario.isNotBlank()) {
            db.collection(COLECCION_LUGARES)
                .whereEqualTo("nombre", nombre)
                .whereEqualTo("emailUsuario", emailUsuario)
        } else {
            db.collection(COLECCION_LUGARES)
                .whereEqualTo("nombre", nombre)
        }

    private companion object {
        const val COLECCION_LUGARES = "lugares"
        const val TIMEOUT_ESCRITURA_MS = 4_000L
        const val TIMEOUT_LECTURA_MS = 8_000L
    }
}
