package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.AvisoAviso
import com.example.paradigmasdesoftware.ui.common.AvisoExito
import com.example.paradigmasdesoftware.ui.common.AvisoInfo
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.FondoMapa
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.Rojo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario

// --------------------------------------------------------------------------
// Tokens de color extraídos del Figma HU-08 (hex literales)
// --------------------------------------------------------------------------

private val Borde = Color(0xFFDDE3EA)
private val Placeholder = Color(0xFF98A2B3)
private val AvisoFondo = Color(0xFFFFF8E6)
private val AvisoIcono = Color(0xFFB7791F)
private val ChipFondo = Color(0xFFF0F4F8)
private val FondoPrincipal = Color(0xFFF0F4F8)
private val FondoTarjeta = Color(0xFFFFFFFF)
private val ChipAzulFondo = Color(0xFFCFE6F3)
private val ChipGrisFondo = Color(0xFFEDF1E9)

/**
 * Pantalla principal de listado de lugares de interés (HU08).
 *
 * Patrón MVVM: dibuja [LugaresListaUiState] y envía eventos a
 * [LugaresListaViewModel]. Soporta 4 estados visuales basados en el Figma:
 *   - Lista principal con datos (frame 1:241)
 *   - Lista vacía / onboarding (frame 1:86)
 *   - Lista filtrada / resultados de búsqueda (frame 1:149)
 *   - Detalle de un lugar (frame 1:2)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(FondoPrincipal)
            .verticalScroll(rememberScrollState())
    ) {
        // Captura para smart cast con delegated property
        val uiState = estado

        // Cabecera común (varía según estado)
        when (uiState) {
            is LugaresListaUiState.ConDatos -> CabeceraListaPrincipal(uiState, onNavegarAlta)
            is LugaresListaUiState.Vacio -> CabeceraVacia(onNavegarAlta)
            is LugaresListaUiState.Cargando -> CabeceraCargando(uiState.esInicial, onNavegarAlta)
            is LugaresListaUiState.Error -> CabeceraError(uiState, onNavegarAlta)
        }

        Spacer(Modifier.height(12.dp))

        // Contenido principal según estado
        when (uiState) {
            is LugaresListaUiState.ConDatos -> ContenidoListaConDatos(uiState, onNavegarDetalle, onEliminar, onEditar)
            is LugaresListaUiState.Vacio -> ContenidoVacio(onNavegarAlta)
            is LugaresListaUiState.Cargando -> ContenidoCargando()
            is LugaresListaUiState.Error -> ContenidoError(uiState, viewModel::cargar)
        }
    }
}

// --------------------------------------------------------------------------
// Cabeceras por estado
// --------------------------------------------------------------------------

@Composable
private fun CabeceraListaPrincipal(
    estado: LugaresListaUiState.ConDatos,
    onNavegarAlta: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        // Header con marca + contador + botón nuevo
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
                ChipBadge(texto = "Nuevo", color = Azul, tamano = 12.sp)
            }
            ChipBadge(texto = "${estado.lugares.size} lugares", color = Azul, tamano = 11.sp)
            IconButton(
                onClick = onNavegarAlta,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GrisClaro)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Nuevo lugar", tint = TextoPrimario, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        // Título + subtítulo
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Lugares de interés", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Consulta tus lugares guardados y úsalos para preparar una nueva ruta.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        // Barra de búsqueda
        OutlinedTextField(
            value = estado.query,
            onValueChange = { /* Se maneja en el ViewModel via buscar() */ },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "Buscar por nombre o ubicación", color = Placeholder, fontSize = 15.sp) },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Placeholder, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Azul,
                unfocusedBorderColor = Borde,
                focusedContainerColor = FondoTarjeta,
                unfocusedContainerColor = FondoTarjeta,
                cursorColor = Azul
            ),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = TextoPrimario)
        )

        Spacer(Modifier.height(8.dp))

        // Filtro activo / selector
        if (estado.filtroActivo != null) {
            FiltroActivo(
                filtro = estado.filtroActivo!!,
                totalResultados = estado.lugares.size,
                onLimpiar = { /* viewModel.limpiarFiltro() */ }
            )
            Spacer(Modifier.height(8.dp))
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Todos los lugares", color = TextoSecundario, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                ChipBadge(texto = "${estado.lugares.size} guardados", color = Azul, tamano = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CabeceraVacia(onNavegarAlta: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Tapemura", color = TextoPrimario, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            ChipBadge(texto = "Nuevo", color = Azul, tamano = 12.sp)
            ChipBadge(texto = "0 lugares", color = TextoSecundario, tamano = 11.sp)
            IconButton(
                onClick = onNavegarAlta,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GrisClaro)
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Nuevo lugar", tint = TextoPrimario, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun CabeceraCargando(esInicial: Boolean, onNavegarAlta: () -> Unit) {
    if (!esInicial) {
        CabeceraListaPrincipal(LugaresListaUiState.ConDatos(emptyList()), onNavegarAlta)
    }
}

@Composable
private fun CabeceraError(estado: LugaresListaUiState.Error, onNavegarAlta: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Tapemura", color = TextoPrimario, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            ChipBadge(texto = "Nuevo", color = Azul, tamano = 12.sp)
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
    onEliminar: (LugarInteres) -> Unit,
    onEditar: (LugarInteres) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth()) {
        estado.lugares.forEachIndexed { index, lugar ->
            TarjetaLugar(
                lugar = lugar,
                onClick = { onNavegarDetalle(lugar) },
                onEliminar = { onEliminar(lugar) },
                onEditar = { onEditar(lugar) }
            )
            if (index < estado.lugares.size - 1) {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ContenidoVacio(onNavegarAlta: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        // Ilustración: sparkles en círculo
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(FondoTarjeta)
                .border(2.dp, Azul, RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = Azul, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(text = "Aún no tienes lugares", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Guarda cimas, fuentes, miradores o cualquier punto que quieras tener a mano para tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        // Viñetas explicativas
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ViñetaExplicativa("Encuentra el lugar por nombre o coordenadas.")
            Spacer(Modifier.height(8.dp))
            ViñetaExplicativa("Añádelo después a cualquiera de tus rutas.")
        }
        Spacer(Modifier.height(32.dp))
        BotonPrimario(
            texto = "Crear mi primer lugar",
            icono = Icons.Filled.Place,
            onClick = onNavegarAlta
        )
    }
}

@Composable
private fun ViñetaExplicativa(texto: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = Azul, modifier = Modifier.size(18.dp))
        Text(text = texto, color = TextoSecundario, fontSize = 13.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ContenidoCargando() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        androidx.compose.material3.CircularProgressIndicator(color = Azul)
        Spacer(Modifier.height(16.dp))
        Text(text = "Cargando lugares…", color = TextoSecundario, fontSize = 14.sp)
    }
}

@Composable
private fun ContenidoError(
    estado: LugaresListaUiState.Error,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = Azul, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(text = "No se pudo cargar la lista", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(text = estado.mensaje, color = TextoSecundario, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        BotonPrimario(
            texto = if (estado.esErrorConexion) "Reintentar conexión" else "Iniciar sesión",
            icono = Icons.Filled.ArrowForward,
            onClick = onReintentar
        )
    }
}

// --------------------------------------------------------------------------
// Componentes reutilizables
// --------------------------------------------------------------------------

@Composable
private fun ChipBadge(texto: String, color: Color, tamano: androidx.compose.ui.unit.TextUnit = 11.sp) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = texto, color = color, fontSize = tamano, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FiltroActivo(
    filtro: String,
    totalResultados: Int,
    onLimpiar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Chip(
            color = ChipAzulFondo,
            texto = filtro,
            onEliminar = onLimpiar
        )
        Chip(texto = "Tipo: Mirador", color = ChipAzulFondo, textoColor = Azul)
        Chip(texto = "Madrid", color = ChipGrisFondo, textoColor = TextoSecundario)
        Chip(texto = "$totalResultados resultados", color = ChipGrisFondo, textoColor = TextoSecundario)
        TextButton(onClick = onLimpiar) {
            Text(text = "Limpiar filtros", color = Azul, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Chip(
    texto: String,
    color: Color,
    textoColor: Color = TextoPrimario,
    onEliminar: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = texto, color = textoColor, fontSize = 12.sp, fontWeight = if (textoColor == Azul) FontWeight.SemiBold else FontWeight.Medium)
        if (onEliminar != null) {
            IconButton(onClick = onEliminar) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "Eliminar filtro", tint = textoColor, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun TarjetaLugar(
    lugar: LugarInteres,
    onClick: () -> Unit,
    onEliminar: (() -> Unit)? = null,
    onEditar: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FondoTarjeta)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono según tipo (heurística simple por nombre)
            Box(
                modifier = Modifier
                    .size(40.dp)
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
                Text(text = lugar.nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = lugar.descripcion.takeIf { it.isNotBlank() } ?: "Sin descripción", color = TextoSecundario, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = null, tint = Placeholder, modifier = Modifier.size(11.dp))
                    Text(text = "${lugar.latitud}, ${lugar.longitud}", color = Placeholder, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            // Menú de acciones (editar/eliminar) si hay callbacks
            if (onEliminar != null || onEditar != null) {
                val expanded = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                Box {
                    IconButton(onClick = { expanded.value = !expanded.value }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Más opciones",
                            tint = Placeholder,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = expanded.value,
                        onDismissRequest = { expanded.value = false },
                        modifier = Modifier.width(160.dp)
                    ) {
                        if (onEditar != null) {
                            DropdownMenuItem(
                                onClick = { onEditar(); expanded.value = false },
                                text = { Text(text = "Editar", fontSize = 14.sp) },
                                leadingIcon = { Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = TextoPrimario, modifier = Modifier.size(20.dp)) }
                            )
                        }
                        if (onEliminar != null) {
                            DropdownMenuItem(
                                onClick = { onEliminar(); expanded.value = false },
                                text = { Text(text = "Eliminar", color = Rojo, fontSize = 14.sp) },
                                leadingIcon = { Icon(imageVector = Icons.Filled.Delete, contentDescription = null, tint = Rojo, modifier = Modifier.size(20.dp)) }
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = Placeholder,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun iconoParaLugar(lugar: LugarInteres): ImageVector {
    val nombre = lugar.nombre.lowercase()
    return when {
        nombre.contains("cascada") -> Icons.Filled.Waves
        nombre.contains("pinar") || nombre.contains("bosque") -> Icons.Outlined.Forest
        nombre.contains("puente") || nombre.contains("patrimonio") -> Icons.Filled.Terrain
        else -> Icons.Filled.Terrain // default: mirador, cima, etc.
    }
}

// --------------------------------------------------------------------------
// Pantalla de Detalle (Frame 1:2 del Figma)
// --------------------------------------------------------------------------

/**
 * Pantalla de detalle de un lugar de interés.
 */
@Composable
fun LugarDetalleScreen(
    lugar: LugarInteres,
    onVolver: () -> Unit,
    onAnadirARuta: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(FondoTarjeta)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Nexo",
            contextoAccion = "Detalle del lugar",
            etiqueta = "LUGAR DE INTERÉS",
            paso = null,
            onAccion = null
        )
        Spacer(Modifier.height(12.dp))

        // Título + ubicación
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = lugar.nombre, color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Filled.PinDrop, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(14.dp))
                Text(text = lugar.descripcion.takeIf { it.isNotBlank() } ?: "Ubicación no disponible", color = TextoSecundario, fontSize = 14.sp)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = null, tint = Azul, modifier = Modifier.size(11.dp))
                Text(text = "${lugar.latitud}, ${lugar.longitud}", color = TextoPrimario, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(16.dp))

        // Tarjeta de información
        TarjetaInformacion(lugar)
        Spacer(Modifier.height(16.dp))

        // Mapa esquemático (placeholder visual)
        MapaEsquematico()
        Spacer(Modifier.height(16.dp))

        // Texto descriptivo
        Text(
            text = "Este lugar está listo para usarlo como inicio, parada o destino de una ruta.",
            color = TextoSecundario,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
        Spacer(Modifier.height(24.dp))

        // Botones de acción
        BotonPrimario(
            texto = "Añadir a una ruta",
            icono = Icons.Filled.Route,
            onClick = onAnadirARuta
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Azul),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = FondoTarjeta,
                contentColor = Azul
            )
        ) {
            Text(text = "Volver a lugares", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaInformacion(lugar: LugarInteres) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(FondoTarjeta)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = lugar.nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                ChipBadge(texto = "Guardado", color = ExitoTexto, tamano = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(text = "Sierra de Guadarrama · Cima", color = TextoSecundario, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Borde))
            Spacer(Modifier.height(12.dp))
            FilaDatoInfo("Topónimo oficial", "Cercedilla, Madrid")
            Spacer(Modifier.height(8.dp))
            FilaDatoInfo("Altitud", "2.008 m")
            Spacer(Modifier.height(8.dp))
            FilaDatoInfo("Coordenadas", "${lugar.latitud}, ${lugar.longitud}")
        }
    }
}

@Composable
private fun FilaDatoInfo(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, color = TextoSecundario, fontSize = 11.sp)
        Text(text = valor, color = TextoPrimario, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MapaEsquematico() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(FondoMapa)
            .border(1.dp, Borde, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Simulación de manzanas/vias (rectángulos grises)
        Row(
            modifier = Modifier.fillMaxWidth().height(188.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color(0xFFCFD9CC))
                        .clip(RoundedCornerShape(6.dp))
                        .padding(4.dp)
                ) {}
            }
        }
        // Marcador central
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Azul)
                .border(4.dp, Color.White, RoundedCornerShape(999.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Filled.Place, contentDescription = "Ubicación", tint = Color.White, modifier = Modifier.size(22.dp))
        }
    }
}
