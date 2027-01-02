package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.ui.common.AvisoFondo
import com.example.paradigmasdesoftware.ui.common.AvisoIcono
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.Borde
import com.example.paradigmasdesoftware.ui.common.BordeSecundario
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.MapaEstatico
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.Placeholder
import com.example.paradigmasdesoftware.ui.common.Rojo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import java.util.Locale

private val FondoPrincipal = Color(0xFFF6F8FB)
private val FondoTarjeta = Color(0xFFFFFFFF)
private val RojoConfirmar = Color(0xFFC43D3D)
private val SeparadorAviso = Color(0xFFEFDDBA)
private val ScrimConfirmacion = Color(0xA8102044)

/**
 * Pantalla principal de listado de lugares de interés (HU08 y HU09).
 *
 * Patrón MVVM: dibuja [LugaresListaUiState] y envía eventos a [LugaresListaViewModel].
 */
@Composable
fun LugaresListaScreen(
    viewModel: LugaresListaViewModel,
    onNavegarAlta: () -> Unit,
    onNavegarDetalle: (LugarInteres) -> Unit,
    onEliminar: (LugarInteres) -> Unit,
    onEditar: (LugarInteres) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoPrincipal)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp)
    ) {
        when (val uiState = estado) {
            is LugaresListaUiState.ConDatos -> {
                CabeceraListaPrincipal(
                    estado = uiState,
                    onNavegarAlta = onNavegarAlta,
                    onBuscar = viewModel::buscar,
                    onLimpiarFiltro = viewModel::limpiarFiltro
                )
                AnimatedVisibility(
                    visible = uiState.mensajeEstado != null,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(200))
                ) {
                    uiState.mensajeEstado?.let { msg ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                            BannerExitoEliminacion(
                                mensaje = msg,
                                onDescartar = viewModel::descartarMensaje
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                ContenidoListaConDatos(
                    estado = uiState,
                    onNavegarDetalle = onNavegarDetalle,
                    onPedirEliminar = onEliminar,
                    onEditar = onEditar,
                    onLimpiarFiltro = viewModel::limpiarFiltro
                )
            }

            is LugaresListaUiState.Vacio -> {
                CabeceraVacia(onNavegarAlta = onNavegarAlta)
                AnimatedVisibility(visible = uiState.mensajeEstado != null) {
                    uiState.mensajeEstado?.let { msg ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                            BannerExitoEliminacion(
                                mensaje = msg,
                                onDescartar = viewModel::descartarMensaje
                            )
                        }
                    }
                }
                ContenidoVacio(onNavegarAlta = onNavegarAlta)
            }

            is LugaresListaUiState.Cargando -> {
                CabeceraVacia(onNavegarAlta = onNavegarAlta)
                ContenidoCargando()
            }

            is LugaresListaUiState.Error -> {
                CabeceraVacia(onNavegarAlta = onNavegarAlta)
                ContenidoError(estado = uiState, onReintentar = { viewModel.cargar() })
            }
        }
    }
}

// --------------------------------------------------------------------------
// Cabeceras por estado
// --------------------------------------------------------------------------

@Composable
private fun CabeceraListaPrincipal(
    estado: LugaresListaUiState.ConDatos,
    onNavegarAlta: () -> Unit,
    onBuscar: (String) -> Unit,
    onLimpiarFiltro: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Tapemura", color = TextoPrimario, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                ChipBadge(texto = "${estado.lugares.size} lugares", color = Azul)
            }
            IconButton(
                onClick = onNavegarAlta,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Azul)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Nuevo lugar",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(text = "Lugares de interés", color = TextoPrimario, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Consulta tus lugares guardados y úsalos para preparar una nueva ruta.",
            color = TextoSecundario,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = estado.query,
            onValueChange = onBuscar,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Buscar por nombre o descripción", color = Placeholder, fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = Placeholder,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = if (estado.query.isNotEmpty()) {
                {
                    IconButton(onClick = onLimpiarFiltro) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Limpiar búsqueda",
                            tint = TextoSecundario,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Azul,
                unfocusedBorderColor = Borde,
                focusedContainerColor = FondoTarjeta,
                unfocusedContainerColor = FondoTarjeta,
                cursorColor = Azul
            ),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = TextoPrimario)
        )

        Spacer(Modifier.height(10.dp))

        if (estado.filtroActivo != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChipBadge(texto = "\"${estado.filtroActivo}\"", color = Azul)
                    Text(
                        text = "${estado.lugares.size} resultados",
                        color = TextoSecundario,
                        fontSize = 12.sp
                    )
                }
                TextButton(onClick = onLimpiarFiltro) {
                    Text(text = "Limpiar", color = Azul, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODOS LOS LUGARES",
                    color = TextoSecundario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "${estado.lugares.size} guardados",
                    color = Azul,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CabeceraVacia(onNavegarAlta: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "Tapemura", color = TextoPrimario, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            ChipBadge(texto = "0 lugares", color = TextoSecundario)
        }
        IconButton(
            onClick = onNavegarAlta,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Azul)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Nuevo lugar",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// --------------------------------------------------------------------------
// Contenidos por estado
// --------------------------------------------------------------------------

@Composable
private fun ContenidoListaConDatos(
    estado: LugaresListaUiState.ConDatos,
    onNavegarDetalle: (LugarInteres) -> Unit,
    onPedirEliminar: (LugarInteres) -> Unit,
    onEditar: (LugarInteres) -> Unit,
    onLimpiarFiltro: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
        if (estado.lugares.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FondoTarjeta)
                    .border(1.dp, Borde, RoundedCornerShape(14.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = Placeholder,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sin resultados para \"${estado.filtroActivo.orEmpty()}\"",
                    color = TextoPrimario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onLimpiarFiltro) {
                    Text(text = "Mostrar todos los lugares", color = Azul, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            estado.lugares.forEachIndexed { index, lugar ->
                TarjetaLugar(
                    lugar = lugar,
                    onClick = { onNavegarDetalle(lugar) },
                    onEliminar = { onPedirEliminar(lugar) },
                    onEditar = { onEditar(lugar) }
                )
                if (index < estado.lugares.size - 1) {
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun ContenidoVacio(onNavegarAlta: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(FondoTarjeta)
                .border(2.dp, Azul, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = Azul, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text(text = "Aún no tienes lugares", color = TextoPrimario, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Guarda cimas, fuentes, miradores o cualquier punto que quieras tener a mano para tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Column(horizontalAlignment = Alignment.Start) {
            VinetaExplicativa("Encuentra el lugar por nombre o coordenadas.")
            Spacer(Modifier.height(8.dp))
            VinetaExplicativa("Añádelo después a cualquiera de tus rutas.")
        }
        Spacer(Modifier.height(28.dp))
        BotonPrimario(
            texto = "Crear mi primer lugar",
            icono = Icons.Filled.Place,
            onClick = onNavegarAlta
        )
    }
}

@Composable
private fun VinetaExplicativa(texto: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = Azul, modifier = Modifier.size(16.dp))
        Text(text = texto, color = TextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun ContenidoCargando() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Azul)
        Spacer(Modifier.height(14.dp))
        Text(text = "Cargando lugares…", color = TextoSecundario, fontSize = 14.sp)
    }
}

@Composable
private fun ContenidoError(
    estado: LugaresListaUiState.Error,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = Azul, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(14.dp))
        Text(
            text = "No se pudo cargar la lista",
            color = TextoPrimario,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = estado.mensaje,
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        BotonPrimario(
            texto = if (estado.esErrorConexion) "Reintentar conexión" else "Reintentar",
            icono = Icons.Filled.ArrowForward,
            onClick = onReintentar
        )
    }
}

// --------------------------------------------------------------------------
// Componentes reutilizables
// --------------------------------------------------------------------------

@Composable
private fun ChipBadge(texto: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text = texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TarjetaLugar(
    lugar: LugarInteres,
    onClick: () -> Unit,
    onEliminar: () -> Unit,
    onEditar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FondoTarjeta)
            .border(1.dp, Borde, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .animateContentSize(animationSpec = tween(200)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AzulClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoParaLugar(lugar),
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lugar.nombre,
                    color = TextoPrimario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lugar.descripcion.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = lugar.descripcion,
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.GpsFixed,
                        contentDescription = null,
                        tint = Placeholder,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.4f, %.4f", lugar.latitud, lugar.longitud),
                        color = Placeholder,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Más opciones",
                        tint = Placeholder,
                        modifier = Modifier.size(22.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false },
                    modifier = Modifier.width(160.dp).background(Color.White)
                ) {
                    DropdownMenuItem(
                        onClick = { menuAbierto = false; onEditar() },
                        text = { Text(text = "Editar", fontSize = 14.sp, color = TextoPrimario) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = TextoPrimario,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenuItem(
                        onClick = { menuAbierto = false; onEliminar() },
                        text = { Text(text = "Eliminar", color = Rojo, fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                tint = Rojo,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

private fun iconoParaLugar(lugar: LugarInteres): ImageVector {
    val nombre = lugar.nombre.lowercase()
    return when {
        nombre.contains("cascada") || nombre.contains("río") || nombre.contains("playa") -> Icons.Filled.Waves
        nombre.contains("pinar") || nombre.contains("bosque") || nombre.contains("parque") -> Icons.Outlined.Forest
        else -> Icons.Filled.Terrain
    }
}

// --------------------------------------------------------------------------
// Banner de confirmación de eliminación (HU-09, Figma 1:2)
// --------------------------------------------------------------------------

@Composable
private fun BannerExitoEliminacion(
    mensaje: String,
    onDescartar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ExitoFondo)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ExitoTexto),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Lugar eliminado",
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = mensaje,
                color = TextoSecundario,
                fontSize = 11.sp
            )
        }
        IconButton(
            onClick = onDescartar,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Cerrar aviso",
                tint = TextoSecundario,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

// --------------------------------------------------------------------------
// Vista previa de eliminación "Antes de eliminarlo" (HU-09, Figma 1:154)
// --------------------------------------------------------------------------

/**
 * Pantalla intermedia de revisión antes de eliminar un lugar (HU-09, Figma 1:154).
 * Muestra la ficha del lugar seleccionado, el aviso de consecuencias y los botones
 * "Continuar con eliminación" (abre [DialogoConfirmarEliminacion]) y "Cancelar".
 */
@Composable
fun VistaPreviaEliminacionScreen(
    lugar: LugarInteres,
    onVolver: () -> Unit,
    onConfirmarEliminacion: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    if (mostrarConfirmacion) {
        DialogoConfirmarEliminacion(
            lugar = lugar,
            onCancelar = { mostrarConfirmacion = false },
            onConfirmar = {
                mostrarConfirmacion = false
                onConfirmarEliminacion()
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        // Barra superior (Figma 1:163 / 1:110)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onVolver,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GrisClaro)
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = TextoPrimario,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Tapemura",
                    color = Azul,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Revisar eliminación",
                    color = TextoSecundario,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Introducción (Figma 1:170)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Antes de eliminarlo",
                    color = TextoPrimario,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Comprueba los datos de este lugar para evitar cambios inesperados.",
                    color = TextoSecundario,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            // Ficha del lugar seleccionado (Figma 1:173)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GrisClaro)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Navy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconoParaLugar(lugar),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = lugar.nombre,
                        color = TextoPrimario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (lugar.descripcion.isNotBlank()) {
                        Text(
                            text = lugar.descripcion,
                            color = TextoSecundario,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.4f, %.4f", lugar.latitud, lugar.longitud),
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Tarjeta informativa de consecuencias "Qué ocurrirá" (Figma 1:205)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AvisoFondo)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = AvisoIcono,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Qué ocurrirá",
                        color = TextoPrimario,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(SeparadorAviso)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.RemoveCircleOutline,
                        contentDescription = null,
                        tint = AvisoIcono,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "El lugar se quitará de tus lugares guardados y de las rutas donde esté incluido.",
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = ExitoTexto,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Las rutas se conservarán y podrás editarlas después.",
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Acciones inferiores (Figma 1:221)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BotonPrimario(
                texto = "Continuar con eliminación",
                icono = Icons.Filled.ArrowForward,
                onClick = { mostrarConfirmacion = true }
            )
            TextButton(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Text(
                    text = "Cancelar",
                    color = TextoSecundario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// --------------------------------------------------------------------------
// Modal / Sheet de confirmación de eliminación (HU-09, Figma 1:102)
// --------------------------------------------------------------------------

@Composable
fun DialogoConfirmarEliminacion(
    lugar: LugarInteres,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit
) {
    Dialog(
        onDismissRequest = onCancelar,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScrimConfirmacion)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCancelar
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color.White)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Tirador superior (Figma 1:133)
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Borde)
                )

                // Icono circular de confirmación (Figma 1:134)
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(GrisClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        tint = TextoPrimario,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Mensaje (Figma 1:138)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "¿Eliminar ${lugar.nombre}?",
                        color = TextoPrimario,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Se quitará de tus lugares guardados. Las rutas existentes no se eliminarán.",
                        color = TextoSecundario,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Aviso irreversible (Figma 1:141)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GrisClaro)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = TextoPrimario,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Esta acción no se puede deshacer.",
                        color = TextoPrimario,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Acciones (Figma 1:146: Cancelar arriba, Eliminar lugar rojo abajo)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Borde),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = TextoPrimario
                        )
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = onConfirmar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RojoConfirmar,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Eliminar lugar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(9.dp))
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------
// Pantalla unificada de Detalle (reutilizada por HU-08, HU-09 y HU-10)
// --------------------------------------------------------------------------

/**
 * Pantalla de detalle de un lugar de interés (Figma HU-08 1:2, HU-09 1:229, HU-10 1:300).
 */
@Composable
fun LugarDetalleScreen(
    lugar: LugarInteres,
    onVolver: () -> Unit,
    onAnadirARuta: () -> Unit,
    onEditar: () -> Unit = {},
    onEliminar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FondoTarjeta)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Tapemura",
            contextoAccion = "Detalle del lugar",
            etiqueta = "LUGAR DE INTERÉS",
            paso = null,
            onAccion = null
        )
        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = lugar.nombre,
                color = TextoPrimario,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            if (lugar.descripcion.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PinDrop,
                        contentDescription = null,
                        tint = TextoSecundario,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(text = lugar.descripcion, color = TextoSecundario, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(14.dp))

            MapaEstatico(
                latitud = lugar.latitud,
                longitud = lugar.longitud,
                altura = 200.dp,
                zoom = 14
            )
            Spacer(Modifier.height(14.dp))

            TarjetaInformacion(lugar)
            Spacer(Modifier.height(12.dp))

            Text(
                text = "Este lugar está listo para usarlo como inicio, parada o destino de una ruta.",
                color = TextoSecundario,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimario(
                texto = "Añadir a una ruta",
                icono = Icons.Filled.Route,
                onClick = onAnadirARuta
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEditar,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BordeSecundario),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextoPrimario)
                ) {
                    Icon(imageVector = Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(text = "Editar", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onEliminar,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Rojo.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rojo)
                ) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(text = "Eliminar", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TarjetaInformacion(lugar: LugarInteres) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FondoTarjeta)
            .border(1.dp, Borde, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lugar.nombre,
                    color = TextoPrimario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ChipBadge(texto = "Guardado", color = ExitoTexto)
            }
            if (lugar.descripcion.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(text = lugar.descripcion, color = TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Borde))
            Spacer(Modifier.height(10.dp))
            FilaDatoInfo("Latitud", String.format(Locale.US, "%.4f", lugar.latitud))
            Spacer(Modifier.height(6.dp))
            FilaDatoInfo("Longitud", String.format(Locale.US, "%.4f", lugar.longitud))
        }
    }
}

@Composable
private fun FilaDatoInfo(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, color = TextoSecundario, fontSize = 12.sp)
        Text(text = valor, color = TextoPrimario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
