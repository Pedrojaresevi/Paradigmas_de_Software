package com.example.paradigmasdesoftware.repositorio

import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.modelo.Coordenadas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Implementación real contra la API de geocoding de Mapbox (patrón Adapter).
 *
 * Traduce el contrato HTTP de Mapbox (geojson con features) al contrato de
 * dominio [GeocodificadorRepo]: devuelve las coordenadas del primer resultado
 * o null si la búsqueda no coincide con ninguna ubicación real (HU07-E02).
 *
 * Usa el token público de Mapbox del proyecto (clave "pk.", pensada para
 * residir en el cliente) y el endpoint de geocodificación directa v6.
 * Documentación: https://docs.mapbox.com/api/search/geocoding/
 */
class MapboxGeocodificadorRepo : GeocodificadorRepo {

    override suspend fun geocodificar(toponimo: String): Coordenadas? =
        withContext(Dispatchers.IO) {
            val consulta = URLEncoder.encode(toponimo.trim(), "UTF-8")
            val url = URL(
                "https://api.mapbox.com/search/geocode/v6/forward" +
                    "?q=$consulta" +
                    "&language=es" +
                    "&limit=1" +
                    "&access_token=$TOKEN_MAPBOX"
            )

            val conexion = url.openConnection() as HttpURLConnection
            try {
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 10_000
                conexion.readTimeout = 10_000
                conexion.setRequestProperty("User-Agent", "Tapemura/ParadigmasdeSoftware")

                if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                    throw NoConnectionException()
                }

                val cuerpo = conexion.inputStream.bufferedReader().use { it.readText() }
                primerResultado(cuerpo)
            } catch (ex: IOException) {
                // Sin red no se puede distinguir "no existe" de "no se pudo
                // buscar": se informa del fallo de comunicación, que es lo real.
                throw NoConnectionException()
            } finally {
                conexion.disconnect()
            }
        }

    /** Extrae las coordenadas del primer feature del geojson de Mapbox. */
    private fun primerResultado(cuerpo: String): Coordenadas? {
        val features = JSONObject(cuerpo).optJSONArray("features") ?: return null
        if (features.length() == 0) return null

        // Mapbox devuelve [longitud, latitud] (orden geojson).
        val coordenadas = features
            .getJSONObject(0)
            .getJSONObject("geometry")
            .getJSONArray("coordinates")
        val longitud = coordenadas.getDouble(0)
        val latitud = coordenadas.getDouble(1)
        return Coordenadas(latitud = latitud, longitud = longitud)
    }

    private companion object {
        /** Token público de uso limitado de la cuenta de Mapbox del proyecto. */
        const val TOKEN_MAPBOX =
            "pk.eyJ1IjoicGVkcm9qYXJlc2V2aSIsImEiOiJjbXkzb2M0aW4wb3Y3MnhvMXhjaHFibTRpIn0.NEgBTbpdcXEqxnsBd6h8MQ"
    }
}
