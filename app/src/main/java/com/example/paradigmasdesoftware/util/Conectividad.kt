package com.example.paradigmasdesoftware.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Comprobación real de conectividad a red (patrón Adapter).
 *
 * Los repositorios la usan para implementar hayConexion() sin depender de
 * Firebase: la red es un estado del dispositivo, no del proveedor de datos.
 */
object Conectividad {

    /** true si el dispositivo tiene una red activa con acceso a Internet. */
    fun hayConexion(context: Context): Boolean {
        val gestor = context.applicationContext
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val red = gestor.activeNetwork ?: return false
        val capacidades = gestor.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
