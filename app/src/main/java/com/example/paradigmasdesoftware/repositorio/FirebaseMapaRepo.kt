package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/**
 * Implementación real contra el proveedor externo de cartografía (patrón
 * Adapter).
 *
 * Comprueba que el servicio de mapas responde consultando la URL del estilo
 * que usa la app: el estilo raster de Mapbox con el token público del
 * proyecto (BuildConfig.MAPBOX_TOKEN); si el token no está configurado, el
 * estilo público de demotiles de MapLibre. Ningún AT usa esta clase: las
 * pruebas de aceptación trabajan con dobles en memoria.
 */
class FirebaseMapaRepo : MapaRepo {

    override suspend fun hayDisponible(): Boolean =
        withContext(Dispatchers.IO) {
            val token = BuildConfig.MAPBOX_TOKEN
            val estilo = if (token.isBlank()) {
                ESTILO_DEMOTILES
            } else {
                "https://api.mapbox.com/styles/v1/mapbox/streets-v12" +
                    "?access_token=$token"
            }

            try {
                val conexion = URL(estilo).openConnection() as HttpURLConnection
                try {
                    conexion.requestMethod = "GET"
                    conexion.connectTimeout = 8_000
                    conexion.readTimeout = 8_000
                    conexion.responseCode == HttpURLConnection.HTTP_OK
                } finally {
                    conexion.disconnect()
                }
            } catch (ex: Exception) {
                // Sin red (o sin servicio) el mapa no está disponible.
                false
            }
        }

    private companion object {
        /** Estilo público de MapLibre usado cuando no hay token de Mapbox. */
        const val ESTILO_DEMOTILES = "https://demotiles.maplibre.org/style.json"
    }
}
