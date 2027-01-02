package com.example.paradigmasdesoftware.repositorio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.paradigmasdesoftware.modelo.Vehiculo
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Implementación real contra Firebase (Firestore).
 * ATDD: sin implementar todavía, lanza error para que las pruebas de aceptación fallen.
 */
class FirebaseVehiculoRepo(
    private val context: Context? = null,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : VehiculoRepo {

    override suspend fun darAltaVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun listarVehiculos(): List<Vehiculo> {
        val snapshot = db.collection("vehiculos").get().await()
        return snapshot.documents.mapNotNull { doc ->
            val matricula = doc.getString("matricula") ?: doc.id
            if (matricula.isBlank()) {
                null
            } else {
                Vehiculo(
                    matricula = matricula,
                    marca = doc.getString("marca") ?: "",
                    modelo = doc.getString("modelo") ?: "",
                    emailUsuario = doc.getString("emailUsuario") ?: ""
                )
            }
        }
    }


    override suspend fun eliminarVehiculo(vehiculo: Vehiculo): Boolean {
        val coleccion = db.collection("vehiculos")
        val snapshot = coleccion
            .whereEqualTo("matricula", vehiculo.matricula)
            .get()
            .await()

        if (!snapshot.isEmpty) {
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
            return true
        }

        val docPorId = coleccion.document(vehiculo.matricula).get().await()
        if (docPorId.exists()) {
            docPorId.reference.delete().await()
            return true
        }
        return false
    }

    override suspend fun modificarVehiculo(vehiculo: Vehiculo): Boolean {
        // TODO ATDD: implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun guardarTipoCombustible(vehiculo: Vehiculo, tipoCombustible: String): Boolean {
        // TODO ATDD (HU17): implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun existeVehiculo(matricula: String): Boolean {
        // TODO ATDD (HU17): implementar con Firebase en mini-iteraciones
        throw NotImplementedError("SUT sin implementar todavía")
    }

    override suspend fun hayConexion(): Boolean {
        val ctx = context ?: return true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val red = cm.activeNetwork ?: return false
        val capacidades = cm.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
