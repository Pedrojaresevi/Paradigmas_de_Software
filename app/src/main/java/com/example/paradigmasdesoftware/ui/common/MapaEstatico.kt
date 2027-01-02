package com.example.paradigmasdesoftware.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.RoundedCornersTransformation

/**
 * Mapa estático real via Mapbox Static Images API.
 *
 * Genera la URL: https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/
 *   pin-s+356AE6({lon},{lat})/{lon},{lat},{zoom},0,0/{width}x{height}?access_token=...
 *
 * Usa Coil (AsyncImage) para carga asíncrona, cache y placeholder.
 */
@Composable
fun MapaEstatico(
    latitud: Double,
    longitud: Double,
    altura: Dp,
    zoom: Int = 15,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val url = remember(latitud, longitud, zoom) {
        construirUrlMapbox(context, latitud, longitud, zoom)
    }

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .transformations(RoundedCornersTransformation(18f))
            .build(),
        contentDescription = "Mapa en $latitud, $longitud",
        modifier = modifier
            .fillMaxWidth()
            .height(altura)
            .clip(RoundedCornerShape(18.dp)),
        contentScale = ContentScale.Crop
    )
}

/**
 * Construye la URL de Mapbox Static Images API.
 *
 * Formato: https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/
 *   pin-s+{color}({lon},{lat})/{lon},{lat},{zoom},0,0/{width}x{height}@2x?access_token={token}
 *
 * - pin-s+356AE6 = pin pequeño color azul primario
 * - @2x = retina (mayor calidad en móviles)
 * - width/height se calculan en px desde Dp
 */
private fun construirUrlMapbox(context: android.content.Context, latitud: Double, longitud: Double, zoom: Int): String {
    val token = TokenMapbox.TOKEN
    val density = context.resources.displayMetrics.density
    val anchoPx = ((390 - 48) * density * 2).toInt() // @2x, ancho pantalla - márgenes
    val altoPx = (188 * density * 2).toInt() // altura base * 2

    return "https://api.mapbox.com/styles/v1/mapbox/streets-v12/static/" +
        "pin-s+356AE6($longitud,$latitud)/" +
        "$longitud,$latitud,$zoom,0,0/" +
        "${anchoPx}x${altoPx}@2x" +
        "?access_token=$token"
}

private object TokenMapbox {
    /** Token público de Mapbox (uso limitado, gratuito). */
    const val TOKEN =
        "pk.eyJ1IjoicGVkcm9qYXJlc2V2aSIsImEiOiJjbXkzb2M0aW4wb3Y3MnhvMXhjaHFibTRpIn0.NEgBTbpdcXEqxnsBd6h8MQ"
}
