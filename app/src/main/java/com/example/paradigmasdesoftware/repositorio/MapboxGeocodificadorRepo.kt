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
import java.text.Normalizer
import kotlin.math.abs

/**
 * Implementación real contra la API de geocoding de Mapbox v6 (patrón Adapter).
 *
 * Mejoras de relevancia y precisión:
 * 1. Prioriza núcleos de población y lugares prominentes (`place`, `locality`,
 *    `neighborhood`, `district`, `region`) antes que calles/avenidas (`street`,
 *    `address`), de modo que búsquedas como "Puerto de Sagunto" devuelven primero
 *    la localidad y no calles homónimas en otros municipios.
 * 2. Deduplica resultados repetidos (mismo nombre + ubicación o coordenadas
 *    prácticamente idénticas).
 * 3. Cuando el usuario especifica provincia y/o municipio, filtra estrictamente
 *    contra el contexto administrativo real devuelto por Mapbox; si no existe
 *    ninguna coincidencia en esa provincia/municipio, devuelve lista vacía.
 */
class MapboxGeocodificadorRepo : GeocodificadorRepo {

    private data class FeatureMapbox(
        val resultado: ResultadoGeocodificacion,
        val tipoRaw: String,
        val contextoAdmin: String
    )

    override suspend fun geocodificar(toponimo: String): Coordenadas? {
        val primero = buscarAlternativas(consulta = toponimo, limite = 1).firstOrNull()
            ?: return null
        return Coordenadas(latitud = primero.latitud, longitud = primero.longitud)
    }

    override suspend fun buscarAlternativas(
        consulta: String,
        limite: Int,
        provincia: String,
        municipio: String
    ): List<ResultadoGeocodificacion> = withContext(Dispatchers.IO) {
        val texto = consulta.trim()
        if (texto.isEmpty()) return@withContext emptyList()

        val consultaCompleta = buildList {
            add(texto)
            if (municipio.isNotBlank()) add(municipio.trim())
            if (provincia.isNotBlank() && !provincia.equals(municipio, ignoreCase = true)) {
                add(provincia.trim())
            }
        }.joinToString(", ")

        // 1ª pasada: priorizar entidades geográficas prominentes (ciudades, localidades, barrios, etc.)
        val lugares = consultarMapbox(
            consulta = consultaCompleta,
            tipos = "place,locality,neighborhood,district,region",
            limite = 10
        )

        // 2ª pasada: complementar con direcciones/calles si hay pocos resultados
        val calles = if (lugares.size < limite) {
            consultarMapbox(
                consulta = consultaCompleta,
                tipos = "street,address,postcode",
                limite = 6
            )
        } else {
            emptyList()
        }

        val combinados = lugares + calles

        // Filtrado estricto por provincia y municipio si el usuario los seleccionó
        val filtrados = combinados.filter { feature ->
            val cumpleProvincia = provincia.isBlank() ||
                coincideProvincia(feature.contextoAdmin, provincia)
            val cumpleMunicipio = municipio.isBlank() ||
                coincideTexto(feature.contextoAdmin, municipio)
            cumpleProvincia && cumpleMunicipio
        }

        val consultaNorm = normalizar(texto)

        // Ordenar por relevancia: coincidencia exacta/prefijo + prominencia de tipo
        val ordenados = filtrados.sortedWith(
            compareBy<FeatureMapbox>(
                { prioridadTipo(it.tipoRaw) },
                { prioridadCoincidencia(normalizar(it.resultado.nombre), consultaNorm) }
            )
        )

        // Deduplicar por nombre+ubicación o cercanía geográfica con mismo nombre
        val unicos = mutableListOf<ResultadoGeocodificacion>()
        val clavesVistas = mutableSetOf<String>()

        for (item in ordenados) {
            if (unicos.size >= limite) break
            val res = item.resultado
            val nombreNorm = normalizar(res.nombre)
            val claveTexto = "$nombreNorm|${normalizar(res.ubicacion)}"
            val duplicadoCercano = unicos.any { existente ->
                normalizar(existente.nombre) == nombreNorm &&
                    abs(existente.latitud - res.latitud) < 0.01 &&
                    abs(existente.longitud - res.longitud) < 0.01
            }
            if (claveTexto !in clavesVistas && !duplicadoCercano) {
                clavesVistas.add(claveTexto)
                unicos.add(res)
            }
        }

        unicos
    }

    private fun consultarMapbox(
        consulta: String,
        tipos: String,
        limite: Int
    ): List<FeatureMapbox> {
        val consultaCodificada = URLEncoder.encode(consulta, "UTF-8")
        val limiteSeguro = limite.coerceIn(1, 10)
        val url = URL(
            "https://api.mapbox.com/search/geocode/v6/forward" +
                "?q=$consultaCodificada" +
                "&language=es" +
                "&country=es" +
                "&types=$tipos" +
                "&autocomplete=true" +
                "&limit=$limiteSeguro" +
                "&access_token=$TOKEN_MAPBOX"
        )

        val conexion = url.openConnection() as HttpURLConnection
        return try {
            conexion.requestMethod = "GET"
            conexion.connectTimeout = 10_000
            conexion.readTimeout = 10_000
            conexion.setRequestProperty("User-Agent", "Tapemura/ParadigmasdeSoftware")

            if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                throw NoConnectionException()
            }

            val cuerpo = conexion.inputStream.bufferedReader().use { it.readText() }
            extraerFeatures(cuerpo)
        } catch (ex: IOException) {
            throw NoConnectionException()
        } finally {
            conexion.disconnect()
        }
    }

    private fun extraerFeatures(cuerpo: String): List<FeatureMapbox> {
        val features = JSONObject(cuerpo).optJSONArray("features") ?: return emptyList()
        val lista = mutableListOf<FeatureMapbox>()

        for (i in 0 until features.length()) {
            val feature = features.optJSONObject(i) ?: continue
            val geometry = feature.optJSONObject("geometry") ?: continue
            val coords = geometry.optJSONArray("coordinates") ?: continue
            if (coords.length() < 2) continue

            val longitud = coords.optDouble(0, Double.NaN)
            val latitud = coords.optDouble(1, Double.NaN)
            if (latitud.isNaN() || longitud.isNaN()) continue

            val props = feature.optJSONObject("properties")
            val nombre = props?.optString("name", "")?.takeIf { it.isNotBlank() }
                ?: props?.optString("name_preferred", "")?.takeIf { it.isNotBlank() }
                ?: "Lugar encontrado"
            val placeFormatted = props?.optString("place_formatted", "")?.takeIf { it.isNotBlank() }
                ?: props?.optString("full_address", "")?.takeIf { it.isNotBlank() }
                ?: ""
            val tipoRaw = props?.optString("feature_type", "").orEmpty().lowercase()

            // Recoger contexto administrativo completo (place, locality, district, region)
            val contextObj = props?.optJSONObject("context")
            val partesContexto = buildList {
                add(nombre)
                add(placeFormatted)
                listOf("locality", "place", "district", "region").forEach { clave ->
                    val nombreCtx = contextObj?.optJSONObject(clave)?.optString("name", "").orEmpty()
                    if (nombreCtx.isNotBlank()) add(nombreCtx)
                }
            }.joinToString(" ")

            lista.add(
                FeatureMapbox(
                    resultado = ResultadoGeocodificacion(
                        nombre = nombre,
                        ubicacion = placeFormatted,
                        descripcion = traducirTipoFeature(tipoRaw),
                        latitud = latitud,
                        longitud = longitud
                    ),
                    tipoRaw = tipoRaw,
                    contextoAdmin = partesContexto
                )
            )
        }
        return lista
    }

    private fun prioridadTipo(tipo: String): Int = when (tipo) {
        "place" -> 0
        "locality" -> 1
        "neighborhood" -> 2
        "district" -> 3
        "region" -> 4
        "postcode" -> 5
        "street" -> 6
        "address", "secondary_address" -> 7
        else -> 8
    }

    private fun prioridadCoincidencia(nombreNorm: String, consultaNorm: String): Int = when {
        nombreNorm == consultaNorm -> 0
        nombreNorm.startsWith(consultaNorm) -> 1
        nombreNorm.contains(consultaNorm) -> 2
        else -> 3
    }

    private fun coincideProvincia(contextoAdmin: String, provincia: String): Boolean {
        val ctx = normalizar(contextoAdmin)
        val variantes = variantesProvincia(provincia)
        return variantes.any { v -> ctx.contains(v) }
    }

    private fun coincideTexto(contextoAdmin: String, filtro: String): Boolean {
        val ctx = normalizar(contextoAdmin)
        val f = normalizar(filtro)
        return f.isNotBlank() && ctx.contains(f)
    }

    private fun variantesProvincia(provincia: String): List<String> {
        val base = normalizar(provincia)
        val extras = when (base) {
            "castellon" -> listOf("castello", "castellon")
            "valencia" -> listOf("valencia")
            "alicante" -> listOf("alicante", "alacant")
            "balears (illes)" -> listOf("balears", "baleares", "mallorca", "menorca", "ibiza")
            "palmas (las)" -> listOf("las palmas", "gran canaria", "lanzarote", "fuerteventura")
            "rioja (la)" -> listOf("la rioja", "rioja")
            "guipuzcoa" -> listOf("guipuzcoa", "gipuzkoa")
            "vizcaya" -> listOf("vizcaya", "bizkaia")
            "alava" -> listOf("alava", "araba")
            "girona" -> listOf("girona", "gerona")
            "lleida" -> listOf("lleida", "lerida")
            "ourense" -> listOf("ourense", "orense")
            "a coruna", "la coruna" -> listOf("coruna")
            else -> listOf(base)
        }
        return (listOf(base) + extras).distinct()
    }

    private fun normalizar(texto: String): String {
        val sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return sinAcentos.lowercase().trim()
    }

    private fun traducirTipoFeature(tipo: String): String = when (tipo) {
        "country" -> "País"
        "region" -> "Región / Comunidad"
        "postcode" -> "Código postal"
        "district" -> "Provincia / Distrito"
        "place" -> "Municipio / Ciudad"
        "locality" -> "Localidad"
        "neighborhood" -> "Barrio / Zona"
        "street" -> "Calle / Vía"
        "address", "secondary_address" -> "Dirección"
        else -> "Lugar geográfico"
    }

    private companion object {
        /** Token público de uso limitado de la cuenta de Mapbox del proyecto. */
        const val TOKEN_MAPBOX =
            "pk.eyJ1IjoicGVkcm9qYXJlc2V2aSIsImEiOiJjbXkzb2M0aW4wb3Y3MnhvMXhjaHFibTRpIn0.NEgBTbpdcXEqxnsBd6h8MQ"
    }
}
