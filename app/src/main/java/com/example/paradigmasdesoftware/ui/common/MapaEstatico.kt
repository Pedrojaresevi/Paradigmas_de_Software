package com.example.paradigmasdesoftware.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.util.Locale

/**
 * Marcador geográfico para representar puntos en [MapaConMarcadores].
 */
data class MarcadorMapa(
    val latitud: Double,
    val longitud: Double,
    val etiqueta: String = ""
)

/**
 * Mapa dinámico real vía Mapbox Static Images API.
 *
 * Nota sobre dimensiones: Mapbox exige `width` y `height` entre 1 y 1280 px
 * (antes de aplicar `@2x`). Usar 600x360@2x produce imágenes retina 1200x720
 * nítidas sin superar nunca el límite de 1280 px en móviles de alta densidad.
 */
@Composable
fun MapaEstatico(
    latitud: Double,
    longitud: Double,
    altura: Dp,
    zoom: Int = 14,
    mostrarEtiquetaCoords: Boolean = true,
    modifier: Modifier = Modifier
) {
    MapaConMarcadores(
        marcadores = listOf(MarcadorMapa(latitud = latitud, longitud = longitud)),
        indiceSeleccionado = 0,
        altura = altura,
        zoom = zoom,
        mostrarEtiquetaCoords = mostrarEtiquetaCoords,
        modifier = modifier
    )
}

/**
 * Mapa dinámico real vía Mapbox Static Images API con soporte para múltiples
 * marcadores (p. ej. alternativas de topónimo en HU-07).
 *
 * El marcador en [indiceSeleccionado] se destaca en azul primario (`pin-l+356AE6`)
 * y centra la cámara sobre él; el resto aparecen en gris (`pin-s+667085`).
 */
@Composable
fun MapaConMarcadores(
    marcadores: List<MarcadorMapa>,
    indiceSeleccionado: Int,
    altura: Dp,
    zoom: Int = 12,
    mostrarEtiquetaCoords: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val seleccionado = marcadores.getOrNull(indiceSeleccionado) ?: marcadores.firstOrNull()
    val lat = seleccionado?.latitud ?: 40.4168
    val lon = seleccionado?.longitud ?: -3.7038

    val url = remember(marcadores, indiceSeleccionado, zoom, altura) {
        construirUrlMapbox(
            marcadores = marcadores,
            indiceSeleccionado = indiceSeleccionado,
            centroLat = lat,
            centroLon = lon,
            zoom = zoom,
            alturaDp = altura.value
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(altura)
            .clip(RoundedCornerShape(18.dp))
            .background(FondoMapa)
            .border(1.dp, Borde, RoundedCornerShape(18.dp))
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(url)
                .crossfade(250)
                .build(),
            contentDescription = "Mapa en ${formatearCoords(lat, lon)}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(FondoMapa),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = Azul,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Cargando mapa…",
                            color = TextoSecundario,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(FondoMapa)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = Azul,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "No se pudo cargar el mapa",
                            color = TextoPrimario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Comprueba tu conexión a Internet",
                            color = TextoSecundario,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        )

        if (mostrarEtiquetaCoords) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.94f))
                    .border(1.dp, Borde, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = formatearCoords(lat, lon),
                    color = TextoPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun formatearCoords(latitud: Double, longitud: Double): String =
    String.format(Locale.US, "%.4f, %.4f", latitud, longitud)

/**
 * Construye una URL válida para Mapbox Static Images API (<= 1280px por lado).
 * Coloca primero los pines secundarios y al final el seleccionado para que
 * quede siempre por encima visualmente.
 */
private fun construirUrlMapbox(
    marcadores: List<MarcadorMapa>,
    indiceSeleccionado: Int,
    centroLat: Double,
    centroLon: Double,
    zoom: Int,
    alturaDp: Float
): String {
    val anchoPx = 600
    val altoPx = (alturaDp * 1.75f).toInt().coerceIn(220, 640)

    val overlays = buildList {
        marcadores.forEachIndexed { idx, m ->
            if (idx != indiceSeleccionado) {
                add(
                    String.format(
                        Locale.US,
                        "pin-s+667085(%.6f,%.6f)",
                        m.longitud,
                        m.latitud
                    )
                )
            }
        }
        val sel = marcadores.getOrNull(indiceSeleccionado)
        if (sel != null) {
            add(
                String.format(
                    Locale.US,
                    "pin-l+356AE6(%.6f,%.6f)",
                    sel.longitud,
                    sel.latitud
                )
            )
        }
    }.joinToString(",")

    val centro = String.format(Locale.US, "%.6f,%.6f,%d,0,0", centroLon, centroLat, zoom)
    val rutaOverlay = if (overlays.isNotEmpty()) "$overlays/" else ""

    return "https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/" +
        rutaOverlay +
        "$centro/" +
        "${anchoPx}x${altoPx}@2x" +
        "?access_token=${TokenMapbox.TOKEN}"
}

private object TokenMapbox {
    /** Token público de Mapbox (uso limitado, gratuito). */
    const val TOKEN =
        "pk.eyJ1IjoicGVkcm9qYXJlc2V2aSIsImEiOiJjbXkzb2M0aW4wb3Y3MnhvMXhjaHFibTRpIn0.NEgBTbpdcXEqxnsBd6h8MQ"
}
