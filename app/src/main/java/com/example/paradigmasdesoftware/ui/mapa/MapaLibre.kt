package com.example.paradigmasdesoftware.ui.mapa

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.paradigmasdesoftware.BuildConfig
import com.example.paradigmasdesoftware.R
import com.example.paradigmasdesoftware.modelo.Coordenadas
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

// --------------------------------------------------------------------------
// Punto de partida del mapa (los mockups de Figma están situados en Madrid)
// --------------------------------------------------------------------------

private val CENTRO_INICIAL = Coordenadas(latitud = 40.4158, longitud = -3.7147)
private const val ZOOM_INICIAL = 14.0
private const val ZOOM_MINIMO_PARA_RECENTRAR = 12.0

/** Estilo sin token (BuildConfig.MAPBOX_TOKEN vacío): demotiles de MapLibre. */
private const val ESTILO_SIN_TOKEN = "https://demotiles.maplibre.org/style.json"

/** Estado recordado entre recomposiciones del mapa (vista y cámara). */
private class PortadorMapa {
    var vista: MapView? = null
    var mapa: MapLibreMap? = null
    var arrancada = false
    var reanudada = false
    var ultimaSolicitudCamara: Int = -1
}

/**
 * Estilo raster propio con los tiles de Mapbox (estilo streets-v12) usando el
 * token público del proyecto. Se pasa como JSON a MapLibre, que lo carga sin
 * necesidad de un archivo intermedio.
 */
private fun estiloMapbox(): String {
    val token = BuildConfig.MAPBOX_TOKEN
    if (token.isBlank()) return ESTILO_SIN_TOKEN
    return """
        {
          "version": 8,
          "name": "Mapbox Streets",
          "sources": {
            "mapbox": {
              "type": "raster",
              "tileSize": 256,
              "tiles": ["https://api.mapbox.com/styles/v1/mapbox/streets-v12/tiles/256/{z}/{x}/{y}?access_token=$token"],
              "attribution": "© Mapbox © OpenStreetMap"
            }
          },
          "layers": [
            { "id": "base", "type": "raster", "source": "mapbox" }
          ]
        }
    """.trimIndent()
}

/**
 * Mapa real (MapLibre + tiles de Mapbox) envuelto para Compose.
 *
 * Comportamiento:
 *  - [centro] + [solicitudCamara]: mueve la cámara cuando llega una solicitud
 *    nueva (búsqueda o «centrar en mi ubicación»); no se opone al paneo del
 *    usuario porque solo se mueve cuando cambia el identificador de solicitud.
 *  - [marcador]: dibuja el punto en su posición geográfica REAL, siguiendo el
 *    mapa al panear y al acercar (proyección a pantalla en cada movimiento).
 *  - [onMapaClic]: devuelve las coordenadas exactas del toque sobre el mapa.
 *  - [contenido]: superposiciones de la UI (barra de búsqueda, botones,
 *    píldoras), que se pintan encima del mapa y respetan su recorte.
 *
 * El ciclo de vida del MapView sigue al de la actividad (start/resume/pause/
 * stop/destroy) para que el mapa no se quede congelado al cambiar de pantalla.
 */
@Composable
fun MapaLibre(
    modifier: Modifier = Modifier,
    centro: Coordenadas? = null,
    solicitudCamara: Int = 0,
    marcador: Coordenadas? = null,
    clicHabilitado: Boolean = true,
    onMapaClic: (Coordenadas) -> Unit = {},
    contenido: @Composable BoxScope.() -> Unit = {}
) {
    val contexto = LocalContext.current
    val cicloDeVida = LocalLifecycleOwner.current
    val portador = remember { PortadorMapa() }
    val densidad = contexto.resources.displayMetrics.density

    // Valores actuales para que los listeners registrados una sola vez lean
    // siempre el último estado (patrón rememberUpdatedState).
    val clicActualizado = rememberUpdatedState(onMapaClic)
    val clicHabilitadoActualizado = rememberUpdatedState(clicHabilitado)
    val marcadorActualizado = rememberUpdatedState(marcador)

    // Posición en dp del marcador sobre la vista del mapa (null sin marcador).
    var puntoEnPantalla by remember { mutableStateOf<Offset?>(null) }

    fun actualizarMarcador() {
        val mapa = portador.mapa ?: return
        val punto = marcadorActualizado.value ?: run {
            puntoEnPantalla = null
            return
        }
        val enPixeles = mapa.projection
            .toScreenLocation(LatLng(punto.latitud, punto.longitud))
        puntoEnPantalla = Offset(enPixeles.x / densidad, enPixeles.y / densidad)
    }

    Box(modifier = modifier.clip(RoundedCornerShape(18.dp))) {
        RememberCicloDeVidaMapa(portador)
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { contextoCreacion ->
                MapLibre.getInstance(contextoCreacion)
                MapView(contextoCreacion).apply {
                    onCreate(null)
                    portador.vista = this

                    // Alinear el mapa con el estado real del ciclo de vida.
                    val estado = cicloDeVida.lifecycle.currentState
                    if (estado.isAtLeast(Lifecycle.State.STARTED)) {
                        onStart()
                        portador.arrancada = true
                    }
                    if (estado.isAtLeast(Lifecycle.State.RESUMED)) {
                        onResume()
                        portador.reanudada = true
                    }

                    getMapAsync { mapa ->
                        portador.mapa = mapa

                        // Sin logotipo ni atribución: el diseño de Figma no los
                        // incluye y su espacio chocaría con los botones.
                        mapa.uiSettings.isLogoEnabled = false
                        mapa.uiSettings.isAttributionEnabled = false

                        mapa.cameraPosition = CameraPosition.Builder()
                            .target(LatLng(CENTRO_INICIAL.latitud, CENTRO_INICIAL.longitud))
                            .zoom(ZOOM_INICIAL)
                            .build()

                        mapa.setStyle(Style.Builder().fromJson(estiloMapbox())) {
                            actualizarMarcador()
                        }

                        mapa.addOnMapClickListener { latLng ->
                            val activo = clicHabilitadoActualizado.value
                            if (activo) {
                                clicActualizado.value(
                                    Coordenadas(
                                        latitud = latLng.latitude,
                                        longitud = latLng.longitude
                                    )
                                )
                            }
                            activo
                        }

                        mapa.addOnCameraMoveListener { actualizarMarcador() }
                        actualizarMarcador()
                    }
                }
            },
            update = { _ ->
                val mapa = portador.mapa ?: return@AndroidView
                val destino = centro
                if (destino != null && solicitudCamara != portador.ultimaSolicitudCamara) {
                    portador.ultimaSolicitudCamara = solicitudCamara
                    val zoomActual = mapa.cameraPosition.zoom
                    mapa.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(destino.latitud, destino.longitud))
                        .zoom(
                            if (zoomActual < ZOOM_MINIMO_PARA_RECENTRAR) {
                                ZOOM_INICIAL
                            } else {
                                zoomActual
                            }
                        )
                        .build()
                }
                actualizarMarcador()
            }
        )

        // Marcador: imagen del diseño anclada a su punto geográfico real.
        val posicion = puntoEnPantalla
        if (marcador != null && posicion != null) {
            Image(
                painter = painterResource(R.drawable.marcador),
                contentDescription = "Marcador del lugar",
                modifier = Modifier
                    .size(72.dp)
                    .offset(x = posicion.x.dp - 36.dp, y = posicion.y.dp - 36.dp)
            )
        }

        contenido()
    }
}

/** Sigue el ciclo de vida de la actividad para no congelar el mapa. */
@Composable
private fun RememberCicloDeVidaMapa(portador: PortadorMapa) {
    val cicloDeVida = LocalLifecycleOwner.current
    DisposableEffect(cicloDeVida, portador) {
        val observador = LifecycleEventObserver { _, evento ->
            val vista = portador.vista ?: return@LifecycleEventObserver
            when (evento) {
                Lifecycle.Event.ON_START -> if (!portador.arrancada) {
                    vista.onStart()
                    portador.arrancada = true
                }

                Lifecycle.Event.ON_RESUME -> if (!portador.reanudada) {
                    vista.onResume()
                    portador.reanudada = true
                }

                Lifecycle.Event.ON_PAUSE -> if (portador.reanudada) {
                    vista.onPause()
                    portador.reanudada = false
                }

                Lifecycle.Event.ON_STOP -> if (portador.arrancada) {
                    vista.onStop()
                    portador.arrancada = false
                }

                Lifecycle.Event.ON_DESTROY -> {
                    vista.onDestroy()
                    portador.vista = null
                }

                else -> Unit
            }
        }
        cicloDeVida.lifecycle.addObserver(observador)
        onDispose {
            cicloDeVida.lifecycle.removeObserver(observador)
            portador.vista?.let { vista ->
                if (portador.reanudada) vista.onPause()
                if (portador.arrancada) vista.onStop()
                vista.onDestroy()
            }
            portador.vista = null
            portador.mapa = null
        }
    }
}
