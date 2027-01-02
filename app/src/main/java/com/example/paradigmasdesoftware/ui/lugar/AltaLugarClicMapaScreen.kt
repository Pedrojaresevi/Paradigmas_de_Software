package com.example.paradigmasdesoftware.ui.lugar

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.composed
import androidx.core.content.ContextCompat
import com.example.paradigmasdesoftware.R
import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.ui.common.AvisoInfo
import com.example.paradigmasdesoftware.ui.common.AvisoAviso
import com.example.paradigmasdesoftware.ui.common.Borde
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.Placeholder
import com.example.paradigmasdesoftware.ui.common.Rojo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import com.example.paradigmasdesoftware.ui.mapa.MapaLibre
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * Flujo de alta de un lugar de interés marcándolo en el mapa (HU11).
 *
 * Replica los cinco frames del diseño de Figma en el orden del estado
 * [PasoAltaClicMapa]; la lógica (validación, geocodificación, persistencia y
 * sesión) vive en [AltaLugarClicMapaViewModel] (patrón MVVM). El mapa es REAL
 * (MapLibre + tiles de Mapbox) y las coordenadas se muestran tal cual se
 * pincharon.
 *
 * @param onSalir abandona el flujo (botón volver / Cancelar).
 * @param onAnadirARuta acción del botón final «Añadir a una ruta» (HU16).
 * @param onVolverALugares acción de «Volver a lugares» (HU08).
 */
@Composable
fun AltaLugarClicMapaScreen(
    viewModel: AltaLugarClicMapaViewModel,
    onSalir: () -> Unit,
    onAnadirARuta: () -> Unit = onSalir,
    onVolverALugares: () -> Unit = onSalir
) {
    val estado by viewModel.uiState.collectAsState()

    when (estado.paso) {
        PasoAltaClicMapa.ELEGIR_METODO -> PantallaElegirMetodo(
            estado = estado,
            onVolver = onSalir,
            onCancelar = onSalir,
            onContinuar = viewModel::onContinuarConMapa
        )

        PasoAltaClicMapa.SELECCIONAR_UBICACION -> PantallaSeleccionarUbicacion(
            estado = estado,
            onVolver = onSalir,
            onCancelar = onSalir,
            onMapaClic = viewModel::onMapaClic,
            onBuscar = viewModel::onBuscarZona,
            onCentrar = viewModel::onCentrarEnUbicacion,
            onSinUbicacion = viewModel::onSinUbicacionActual
        )

        PasoAltaClicMapa.AJUSTAR_UBICACION -> PantallaAjustarUbicacion(
            estado = estado,
            onVolver = onSalir,
            onCancelar = onSalir,
            onMapaClic = viewModel::onMapaClic,
            onCentrar = viewModel::onCentrarEnUbicacion,
            onSinUbicacion = viewModel::onSinUbicacionActual,
            onConfirmar = viewModel::onConfirmarUbicacion,
            onVolverAColocar = viewModel::onVolverAColocar
        )

        PasoAltaClicMapa.COMPLETAR_DATOS -> PantallaCompletarDatos(
            estado = estado,
            onVolver = onSalir,
            onCancelar = onSalir,
            onNombreChange = viewModel::onNombreChange,
            onDescripcionChange = viewModel::onDescripcionChange,
            onCambiarUbicacion = viewModel::onCambiarUbicacion,
            onCrear = viewModel::onCrearLugar
        )

        PasoAltaClicMapa.EXITO -> PantallaExito(
            estado = estado,
            onVolverALugares = onVolverALugares,
            onAnadirARuta = onAnadirARuta
        )
    }
}

// ==========================================================================
// Frame 1 — «Elegir marcar en el mapa» (¿Cómo quieres añadirlo?)
// ==========================================================================

@Composable
private fun PantallaElegirMetodo(
    estado: AltaLugarClicMapaUiState,
    onVolver: () -> Unit,
    onCancelar: () -> Unit,
    onContinuar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Lugares",
            etiqueta = "NUEVO LUGAR",
            paso = estado.pasoNumerico,
            onAccion = onCancelar
        )

        ContenidoDesplazable {
            TituloPaso("¿Cómo quieres añadirlo?")
            SubtituloPaso("Elige la forma más sencilla de localizar tu lugar de interés.")
            Spacer(Modifier.height(18.dp))

            TarjetaMetodo(
                icono = R.drawable.metodo_toponimo,
                titulo = "Buscar por topónimo",
                subtitulo = "Escribe el nombre del lugar y elige el resultado correcto.",
                seleccionada = false,
                onClic = {}
            )
            Spacer(Modifier.height(12.dp))
            TarjetaMetodo(
                icono = R.drawable.metodo_coordenadas,
                titulo = "Usar coordenadas",
                subtitulo = "Introduce la latitud y longitud si ya las conoces.",
                seleccionada = false,
                onClic = {}
            )
            Spacer(Modifier.height(12.dp))
            TarjetaMetodo(
                icono = R.drawable.metodo_mapa,
                titulo = "Marcar en el mapa",
                subtitulo = "Toca el mapa para situar manualmente el punto exacto.",
                seleccionada = true,
                onClic = {}
            )

            Spacer(Modifier.height(16.dp))
            AvisoInfo(
                titulo = null,
                cuerpo = "Podrás centrar el mapa en tu ubicación actual y ajustar " +
                    "el marcador antes de guardar."
            )
        }

        BotonPrimario(
            texto = "Continuar con el mapa",
            onClick = onContinuar,
            icono = Icons.Filled.ChevronRight
        )
        Spacer(Modifier.height(6.dp))
        TextoCancelar(onCancelar)
    }
}

@Composable
private fun TarjetaMetodo(
    icono: Int,
    titulo: String,
    subtitulo: String,
    seleccionada: Boolean,
    onClic: () -> Unit
) {
    val borde = if (seleccionada) Azul else Borde
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (seleccionada) AzulClaro else Color.White)
            .border(1.5.dp, borde, RoundedCornerShape(12.dp))
            .then(
                if (seleccionada) Modifier else Modifier.border(1.dp, Borde, RoundedCornerShape(12.dp))
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                color = TextoPrimario,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitulo,
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
        }
        Spacer(Modifier.width(10.dp))
        Image(
            painter = painterResource(
                if (seleccionada) R.drawable.check_azul else R.drawable.chevron
            ),
            contentDescription = if (seleccionada) "Seleccionado" else null,
            modifier = Modifier.size(if (seleccionada) 26.dp else 22.dp)
        )
    }
}

// ==========================================================================
// Frame 2 — «Seleccionar ubicación en el mapa» (Marca una ubicación)
// ==========================================================================

@Composable
private fun PantallaSeleccionarUbicacion(
    estado: AltaLugarClicMapaUiState,
    onVolver: () -> Unit,
    onCancelar: () -> Unit,
    onMapaClic: (Double, Double) -> Unit,
    onBuscar: (String) -> Unit,
    onCentrar: (Coordenadas) -> Unit,
    onSinUbicacion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Nuevo lugar",
            etiqueta = "NUEVO LUGAR",
            paso = estado.pasoNumerico,
            onAccion = onCancelar
        )

        TituloPaso("Marca una ubicación")
        SubtituloPaso("Busca una zona o toca directamente el punto que quieres guardar.")
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(392.dp)
        ) {
            MapaLibre(
                modifier = Modifier.fillMaxSize(),
                clicHabilitado = true,
                onMapaClic = { punto -> onMapaClic(punto.latitud, punto.longitud) },
                contenido = {
                    BarraBusquedaMapa(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 11.dp),
                        onBuscar = onBuscar
                    )
                    PillInstruccion(
                        texto = "Toca el mapa para marcar el punto",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 15.dp)
                    )
                    BotonUbicacionActual(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 11.dp, bottom = 15.dp),
                        onCentrar = onCentrar,
                        onSinUbicacion = onSinUbicacion
                    )
                }
            )
        }

        Spacer(Modifier.height(14.dp))
        AvisoInfo(
            titulo = "Centrar en mi ubicación",
            cuerpo = "Usa el botón de la esquina del mapa para encontrar " +
                "rápidamente dónde estás."
        )

        Spacer(Modifier.weight(1f))
        TextoCancelar(onCancelar)
    }
}

// ==========================================================================
// Frame 3 — «Ajustar ubicación marcada» (Ajusta el marcador)
// ==========================================================================

@Composable
private fun PantallaAjustarUbicacion(
    estado: AltaLugarClicMapaUiState,
    onVolver: () -> Unit,
    onCancelar: () -> Unit,
    onMapaClic: (Double, Double) -> Unit,
    onCentrar: (Coordenadas) -> Unit,
    onSinUbicacion: () -> Unit,
    onConfirmar: () -> Unit,
    onVolverAColocar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Nuevo lugar",
            etiqueta = "NUEVO LUGAR",
            paso = estado.pasoNumerico,
            onAccion = onCancelar
        )

        TituloPaso("Ajusta el marcador")
        SubtituloPaso("Comprueba el punto y arrastra el pin si necesitas más precisión.")
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(322.dp)
        ) {
            MapaLibre(
                modifier = Modifier.fillMaxSize(),
                centro = estado.coordenadas,
                solicitudCamara = estado.solicitudCamara,
                marcador = estado.coordenadas,
                clicHabilitado = true,
                onMapaClic = { punto -> onMapaClic(punto.latitud, punto.longitud) },
                contenido = {
                    PillCoordenadas(
                        coordenadas = estado.coordenadasFormateadas,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 11.dp, bottom = 11.dp)
                    )
                    BotonUbicacionActual(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 11.dp, bottom = 53.dp),
                        onCentrar = onCentrar,
                        onSinUbicacion = onSinUbicacion
                    )
                }
            )
        }

        Spacer(Modifier.height(12.dp))
        TarjetaUbicacionSeleccionada(estado)

        Spacer(Modifier.height(12.dp))
        AvisoInfo(
            titulo = null,
            cuerpo = "Puedes volver a colocar el marcador tocando otro punto del mapa."
        )

        Spacer(Modifier.weight(1f))
        BotonPrimario(
            texto = "Confirmar ubicación",
            onClick = onConfirmar,
            icono = Icons.Filled.Check
        )
        Spacer(Modifier.height(10.dp))
        BotonSecundario(
            texto = "Volver a colocar el marcador",
            icono = R.drawable.editar,
            onClick = onVolverAColocar
        )
    }
}

/** Tarjeta «Ubicación seleccionada / Precisión alta» con latitud y longitud. */
@Composable
private fun TarjetaUbicacionSeleccionada(estado: AltaLugarClicMapaUiState) {
    val coordenadas = estado.coordenadas ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ubicación seleccionada",
                color = TextoPrimario,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Precisión alta",
                color = ExitoTexto,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Lat. ${grados(c = coordenadas.latitud)}",
                color = TextoSecundario,
                fontSize = 14.sp
            )
            Text(
                text = "Long. ${grados(c = coordenadas.longitud)}",
                color = TextoSecundario,
                fontSize = 14.sp
            )
        }
    }
}

/** Grados con cuatro decimales y signo menos tipográfico («−», U+2212). */
private fun grados(c: Double): String =
    String.format(java.util.Locale.US, "%.4f", c).replace("-", "−")

// ==========================================================================
// Frame 4 — «Completar datos del lugar» (Completa los datos)
// ==========================================================================

@Composable
private fun PantallaCompletarDatos(
    estado: AltaLugarClicMapaUiState,
    onVolver: () -> Unit,
    onCancelar: () -> Unit,
    onNombreChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onCambiarUbicacion: () -> Unit,
    onCrear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Nuevo lugar",
            etiqueta = "NUEVO LUGAR",
            paso = estado.pasoNumerico,
            onAccion = onCancelar
        )

        ContenidoDesplazable {
            TituloPaso("Completa los datos")
            SubtituloPaso("Ponle un nombre para reconocerlo cuando prepares una ruta.")
            Spacer(Modifier.height(10.dp))
            TextoCamposObligatorios()
            Spacer(Modifier.height(14.dp))

            CampoConImagen(
                etiqueta = "Nombre",
                obligatorio = true,
                valor = estado.nombre,
                onCambio = onNombreChange,
                error = estado.errorNombre,
                placeholder = "",
                icono = R.drawable.lugar_input
            )
            Spacer(Modifier.height(16.dp))
            CampoConImagen(
                etiqueta = "Descripción (opcional)",
                obligatorio = false,
                valor = estado.descripcion,
                onCambio = onDescripcionChange,
                error = null,
                placeholder = "",
                icono = R.drawable.align_left,
                multilinea = true
            )

            Spacer(Modifier.height(16.dp))
            CajaUbicacionDatos(estado, onCambiarUbicacion)
        }

        if (estado.mensajeError != null) {
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError!!)
            Spacer(Modifier.height(10.dp))
        }

        BotonPrimario(
            texto = "Crear lugar",
            onClick = onCrear,
            icono = Icons.Filled.Check,
            habilitado = !estado.cargando
        )
        Spacer(Modifier.height(6.dp))
        TextoCancelar(onCancelar)
    }
}

@Composable
private fun TextoCamposObligatorios() {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = TextoSecundario)) {
                append("Los campos marcados con ")
            }
            withStyle(SpanStyle(color = Rojo)) {
                append("*")
            }
            withStyle(SpanStyle(color = TextoSecundario)) {
                append(" son obligatorios.")
            }
        },
        fontSize = 12.sp
    )
}

/** Caja azul «Ubicación seleccionada» con las coordenadas y la acción Cambiar. */
@Composable
private fun CajaUbicacionDatos(
    estado: AltaLugarClicMapaUiState,
    onCambiar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AzulClaro)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.ubicacion_cuadro),
            contentDescription = null,
            modifier = Modifier.size(36.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Ubicación seleccionada",
                color = TextoSecundario,
                fontSize = 12.sp
            )
            Text(
                text = estado.coordenadasFormateadas,
                color = TextoPrimario,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        TextButton(onClick = onCambiar) {
            Text(
                text = "Cambiar",
                color = Azul,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ==========================================================================
// Frame 5 — «Detalle del lugar creado» (¡Lugar creado!)
// ==========================================================================

@Composable
private fun PantallaExito(
    estado: AltaLugarClicMapaUiState,
    onVolverALugares: () -> Unit,
    onAnadirARuta: () -> Unit
) {
    val lugar = estado.lugarCreado
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraExito()

        ContenidoDesplazable {
            Spacer(Modifier.height(18.dp))
            Image(
                painter = painterResource(R.drawable.confirmacion),
                contentDescription = "Lugar creado",
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "¡Lugar creado!",
                color = TextoPrimario,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Ya puedes usar este punto de interés en tus rutas.",
                color = TextoSecundario,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                MapaLibre(
                    modifier = Modifier.fillMaxSize(),
                    centro = estado.coordenadas,
                    solicitudCamara = estado.solicitudCamara,
                    marcador = estado.coordenadas,
                    clicHabilitado = false,
                    contenido = {
                        PillCoordenadas(
                            coordenadas = estado.coordenadasFormateadas,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 11.dp, bottom = 11.dp)
                        )
                        Image(
                            painter = painterResource(R.drawable.ubicacion_actual),
                            contentDescription = null,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 11.dp, bottom = 53.dp)
                                .size(42.dp)
                        )
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
            TarjetaResumen(lugar?.nombre ?: "", estado)

            Spacer(Modifier.height(14.dp))
            CajaExito("La ubicación ya está activa en Nexo.")
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Añadir a una ruta",
            onClick = onAnadirARuta,
            icono = Icons.Filled.Route
        )
        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = onVolverALugares,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = "Volver a lugares",
                color = TextoSecundario,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/** Cabecera sin botón volver: logotipo de Nexo + estado «Creado». */
@Composable
private fun CabeceraExito() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.nexo_logo),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Nexo",
                color = TextoPrimario,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "Creado",
                color = Azul,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Lugar guardado",
                color = TextoSecundario,
                fontSize = 11.sp
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "NUEVO LUGAR",
            color = TextoSecundario,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Paso 3 de 3",
            color = Azul,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Azul)
            )
        }
    }
}

/** Tarjeta de resumen del lugar creado (nombre, tipo, coordenadas y nota). */
@Composable
private fun TarjetaResumen(nombre: String, estado: AltaLugarClicMapaUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.lugar_icono),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombre,
                    color = TextoPrimario,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Lugar de interés",
                    color = TextoSecundario,
                    fontSize = 12.sp
                )
            }
            PillGuardado()
        }

        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Borde)
        )
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Coordenadas",
                color = TextoSecundario,
                fontSize = 13.sp
            )
            Text(
                text = estado.coordenadasFormateadas,
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        val descripcion = estado.descripcion.trim()
        if (descripcion.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = descripcion,
                color = TextoSecundario,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun PillGuardado() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ExitoFondo)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.check_verde2),
            contentDescription = null,
            modifier = Modifier.size(13.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = "Guardado",
            color = ExitoTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CajaExito(texto: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ExitoFondo)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = ExitoTexto,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = texto,
            color = ExitoTexto,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

// ==========================================================================
// Piezas compartidas de los cinco frames
// ==========================================================================

/**
 * Zona de contenido con desplazamiento (los botones quedan anclados abajo).
 * Extensión de [ColumnScope] para poder usar weight/align dentro y fuera.
 */
@Composable
private fun ColumnScope.ContenidoDesplazable(
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        contenido()
    }
}

@Composable
private fun TituloPaso(texto: String) {
    Spacer(Modifier.height(12.dp))
    Text(
        text = texto,
        color = TextoPrimario,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun SubtituloPaso(texto: String) {
    Text(
        text = texto,
        color = TextoSecundario,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
}

@Composable
private fun ColumnScope.TextoCancelar(onCancelar: () -> Unit) {
    TextButton(
        onClick = onCancelar,
        modifier = Modifier.align(Alignment.CenterHorizontally)
    ) {
        Text(
            text = "Cancelar",
            color = TextoSecundario,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** Barra de búsqueda superpuesta al mapa («Buscar una zona o dirección»). */
@Composable
private fun BarraBusquedaMapa(
    modifier: Modifier = Modifier,
    onBuscar: (String) -> Unit
) {
    var texto by remember { mutableStateOf("") }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xF2FFFFFF))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.buscar),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            modifier = Modifier.weight(1f),
            singleLine = true,
            placeholder = {
                Text(
                    text = "Buscar una zona o dirección",
                    color = Placeholder,
                    fontSize = 15.sp
                )
            },
            textStyle = androidx.compose.ui.text.TextStyle(
                color = TextoPrimario,
                fontSize = 15.sp
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(onSearch = { onBuscar(texto) }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = Azul
            )
        )
    }
}

/** Píldora oscura con la instrucción del paso de selección. */
@Composable
private fun PillInstruccion(texto: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Navy.copy(alpha = 0.9f))
            .padding(horizontal = 18.dp, vertical = 11.dp)
    ) {
        Text(
            text = texto,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** Píldora blanca con las coordenadas exactas del marcador. */
@Composable
private fun PillCoordenadas(coordenadas: String, modifier: Modifier = Modifier) {
    if (coordenadas.isEmpty()) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xF2FFFFFF))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.pin_coordenadas),
            contentDescription = null,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = coordenadas,
            color = TextoPrimario,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Botón circular «Centrar en mi ubicación»: pide permiso de ubicación REAL y
 * mueve la cámara a la posición del dispositivo.
 */
@Composable
private fun BotonUbicacionActual(
    modifier: Modifier = Modifier,
    onCentrar: (Coordenadas) -> Unit,
    onSinUbicacion: () -> Unit
) {
    val contexto = LocalContext.current
    val cliente = remember { LocationServices.getFusedLocationProviderClient(contexto) }

    fun centrar() {
        val permiso = ContextCompat.checkSelfPermission(
            contexto, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!permiso) return

        val cancelable = CancellationTokenSource()
        cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelable.token)
            .addOnSuccessListener { ubicacion ->
                if (ubicacion != null) {
                    onCentrar(
                        Coordenadas(
                            latitud = ubicacion.latitude,
                            longitud = ubicacion.longitude
                        )
                    )
                } else {
                    onSinUbicacion()
                }
            }
            .addOnFailureListener { onSinUbicacion() }
    }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) centrar() else onSinUbicacion()
    }

    Image(
        painter = painterResource(R.drawable.ubicacion_actual),
        contentDescription = "Centrar en mi ubicación",
        modifier = modifier
            .size(42.dp)
            .clickableSinIndicador {
                val concedido = ContextCompat.checkSelfPermission(
                    contexto, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (concedido) {
                    centrar()
                } else {
                    lanzador.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
    )
}

/** Botón secundario con borde e icono de imagen (diseño Figma). */
@Composable
private fun BotonSecundario(
    texto: String,
    icono: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .clickableSinIndicador(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto,
            color = Azul,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(8.dp))
        Image(
            painter = painterResource(icono),
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}

/** Campo de texto con etiqueta, icono de imagen y estado de error (Figma). */
@Composable
private fun CampoConImagen(
    etiqueta: String,
    obligatorio: Boolean,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    placeholder: String,
    icono: Int,
    multilinea: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = etiqueta,
                color = TextoPrimario,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            if (obligatorio) {
                Spacer(Modifier.width(4.dp))
                Text(text = "*", color = Rojo, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            singleLine = !multilinea,
            minLines = if (multilinea) 3 else 1,
            placeholder = if (placeholder.isEmpty()) null else {
                { Text(text = placeholder, color = Placeholder, fontSize = 15.sp) }
            },
            leadingIcon = {
                Image(
                    painter = painterResource(icono),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            isError = error != null,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = TextoPrimario,
                fontSize = 15.sp
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = if (multilinea) ImeAction.Default else ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (error != null) Rojo else Azul,
                unfocusedBorderColor = if (error != null) Rojo else Borde,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedLeadingIconColor = Placeholder,
                unfocusedLeadingIconColor = Placeholder,
                focusedTextColor = TextoPrimario,
                unfocusedTextColor = TextoPrimario,
                cursorColor = Azul,
                errorBorderColor = Rojo
            )
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(text = error, color = Rojo, fontSize = 12.sp)
        }
    }
}

/** Clic sin onda de presión (los diseños de Figma no la dibujan). */
private fun Modifier.clickableSinIndicador(onClick: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
}
