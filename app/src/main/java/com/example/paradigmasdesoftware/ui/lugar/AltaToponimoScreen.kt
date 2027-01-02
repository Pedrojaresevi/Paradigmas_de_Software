package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.AvisoAviso
import com.example.paradigmasdesoftware.ui.common.AvisoExito
import com.example.paradigmasdesoftware.ui.common.AvisoInfo
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.CampoTexto
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.FondoMapa
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario

// --------------------------------------------------------------------------
// Tokens del diseño de Figma HU-07 (hex literales, sin variables en Figma)
// --------------------------------------------------------------------------

private val Borde = Color(0xFFDDE3EA)
private val BordeSecundario = Color(0xFFC9D2DE)
private val Placeholder = Color(0xFF98A2B3)
private val AvisoFondo = Color(0xFFFFF8E6)
private val AvisoIcono = Color(0xFFB7791F)
private val ChipFondo = Color(0xFFF0F4F8)

/**
 * Pantalla de alta de un lugar de interés por TOPÓNIMO (HU07).
 *
 * Patrón MVVM: este composable solo dibuja [AltaToponimoUiState] y envía
 * eventos a [AltaToponimoViewModel]; no contiene reglas de negocio.
 * Reproduce los 5 frames del diseño de Figma:
 *   1. Elegir método de alta (topónimo/coordenadas/mapa)
 *   2. Buscar por topónimo (formulario)
 *   3. Resultados de topónimos (alternativas cuando no hay coincidencia exacta)
 *   4. Confirmar topónimo en mapa (previsualización)
 *   5. Detalle del lugar creado (éxito)
 */
@Composable
fun AltaToponimoScreen(
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val pasoActual = when (estado.paso) {
        PasoAltaToponimo.FORMULARIO -> 1
        PasoAltaToponimo.RESULTADOS -> 2
        PasoAltaToponimo.PREVISUALIZACION -> 2
        PasoAltaToponimo.EXITO -> 3
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = when (estado.paso) {
                PasoAltaToponimo.FORMULARIO -> "Cancelar"
                PasoAltaToponimo.RESULTADOS -> "Cancelar"
                PasoAltaToponimo.PREVISUALIZACION -> "Cancelar"
                PasoAltaToponimo.EXITO -> "Tapemura"
            },
            contextoAccion = when (estado.paso) {
                PasoAltaToponimo.FORMULARIO -> "Lugares"
                PasoAltaToponimo.RESULTADOS -> "Búsqueda"
                PasoAltaToponimo.PREVISUALIZACION -> "Confirmación"
                PasoAltaToponimo.EXITO -> "Creado"
            },
            etiqueta = "ALTA POR TOPÓNIMO",
            paso = pasoActual,
            onAccion = onVolver
        )
        Spacer(Modifier.height(12.dp))

        when (estado.paso) {
            PasoAltaToponimo.FORMULARIO -> FormularioBusqueda(estado, viewModel, onVolver)
            PasoAltaToponimo.RESULTADOS -> ResultadosToponimo(estado, viewModel)
            PasoAltaToponimo.PREVISUALIZACION -> PrevisualizacionToponimo(estado, viewModel)
            PasoAltaToponimo.EXITO -> ExitoToponimo(estado, viewModel, onVolver)
        }
    }
}

// --------------------------------------------------------------------------
// Paso 1 (frame 1 de Figma): Elegir método de alta
// --------------------------------------------------------------------------

@Composable
private fun ElegirMetodoAlta(
    onToponimo: () -> Unit,
    onCoordenadas: () -> Unit,
    onMapa: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "¿Cómo quieres añadirlo?", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Elige la forma más sencilla de localizar tu lugar de interés.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))

        TarjetaMetodo(
            icono = Icons.Filled.Search,
            titulo = "Buscar por topónimo",
            subtitulo = "Recomendado",
            descripcion = "Escribe el nombre del lugar y elige el resultado correcto.",
            seleccionado = true,
            onClick = onToponimo
        )
        Spacer(Modifier.height(12.dp))

        TarjetaMetodo(
            icono = Icons.Filled.GpsFixed,
            titulo = "Usar coordenadas",
            subtitulo = null,
            descripcion = "Introduce la latitud y longitud si ya las conoces.",
            seleccionado = false,
            onClick = onCoordenadas
        )
        Spacer(Modifier.height(12.dp))

        TarjetaMetodo(
            icono = Icons.Filled.Place,
            titulo = "Marcar en el mapa",
            subtitulo = null,
            descripcion = "Sitúa manualmente el punto exacto en el mapa.",
            seleccionado = false,
            onClick = onMapa
        )
        Spacer(Modifier.height(20.dp))

        AvisoInfo(
            titulo = "¿Qué es un topónimo?",
            cuerpo = "Es el nombre propio de un lugar geográfico, como una cima, un paraje o una fuente."
        )

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Continuar con topónimo",
            icono = Icons.Filled.ArrowForward,
            onClick = { onToponimo() }
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Text(text = "Cancelar", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaMetodo(
    icono: ImageVector,
    titulo: String,
    subtitulo: String?,
    descripcion: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (seleccionado) AzulClaro else Color.White)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = if (seleccionado) Azul else Borde,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (seleccionado) Azul else GrisClaro),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else TextoPrimario,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = titulo, color = TextoPrimario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    if (subtitulo != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(AzulClaro)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = subtitulo,
                                color = Azul,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(text = descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Placeholder,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// --------------------------------------------------------------------------
// Paso 1 (frame 2): Formulario de búsqueda
// --------------------------------------------------------------------------

@Composable
private fun FormularioBusqueda(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Busca el lugar por su nombre", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Cuantos más datos añadas, más fácil será encontrar el punto correcto.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))

        CampoTexto(
            etiqueta = "Nombre del lugar",
            obligatorio = true,
            valor = estado.toponimo,
            onCambio = viewModel::onToponimoChange,
            error = estado.errorToponimo,
            placeholder = "Ej. Mirador de Valdeiero",
            icono = Icons.Filled.Search
        )
        Spacer(Modifier.height(11.dp))

        Text(text = "Acota la búsqueda (opcional)", color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectorProvincia(
                valor = estado.provincia,
                onCambio = viewModel::onProvinciaChange
            )
            SelectorMunicipio(
                valor = estado.municipio,
                onCambio = viewModel::onMunicipioChange
            )
        }
        Spacer(Modifier.height(12.dp))

        AvisoInfo(
            titulo = "Sugerencias",
            cuerpo = "Prueba el nombre local, evita artículos y añade el municipio si hay varios lugares iguales."
        )

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError!!)
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = if (estado.cargando) "Buscando…" else "Buscar topónimo",
            icono = Icons.Filled.Search,
            onClick = viewModel::buscarToponimo,
            habilitado = !estado.cargando && !estado.toponimoVacio
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Text(text = "Volver", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SelectorProvincia(valor: String, onCambio: (String) -> Unit) {
    // Simplificado: en Figma es un dropdown con "Madrid" preseleccionado.
    // Aquí un campo de texto con etiqueta; se puede mejorar a DropdownMenu real.
    CampoTexto(
        etiqueta = "Provincia",
        obligatorio = false,
        valor = valor,
        onCambio = onCambio,
        error = null,
        placeholder = "Madrid",
        icono = Icons.Filled.Business
    )
}

@Composable
private fun SelectorMunicipio(valor: String, onCambio: (String) -> Unit) {
    CampoTexto(
        etiqueta = "Municipio",
        obligatorio = false,
        valor = valor,
        onCambio = onCambio,
        error = null,
        placeholder = "Cualquiera",
        icono = Icons.Filled.Map
    )
}

// --------------------------------------------------------------------------
// Paso 2 (frame 3): Resultados de topónimos (sin coincidencia exacta)
// --------------------------------------------------------------------------

@Composable
private fun ResultadosToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "No encontramos una coincidencia exacta",
            color = TextoPrimario,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Buscaste \"${estado.toponimo}\" y no hay un topónimo oficial con ese nombre. Te proponemos alternativas cercanas para que puedas seleccionar la correcta.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(13.dp))

        ChipConsulta(
            texto = "Consulta: ${estado.toponimo}",
            onEditar = { viewModel.volverAFormulario() }
        )
        Spacer(Modifier.height(13.dp))

        Text(text = "Quizás te referías a…", color = TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        if (estado.hayAlternativas) {
            estado.alternativas.forEachIndexed { indice, alt ->
                TarjetaResultado(
                    alternativa = alt,
                    seleccionado = indice == estado.indiceSeleccionado,
                    onClick = { viewModel.seleccionarAlternativa(indice) }
                )
                Spacer(Modifier.height(8.dp))
            }
        } else {
            // Estado vacío: solo el mensaje de error (ya mostrado arriba)
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)) {
                AvisoAviso(
                    titulo = "Sin alternativas",
                    cuerpo = "Intenta con otro nombre, añade el municipio o prueba otra forma de alta."
                )
            }
        }

        Spacer(Modifier.height(13.dp))
        AvisoAviso(
            titulo = null,
            cuerpo = "Si ninguna alternativa coincide, puedes volver a editar la búsqueda o intentar otra forma de alta."
        )

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Seleccionar alternativa",
            icono = Icons.Filled.ArrowForward,
            onClick = {
                if (estado.hayAlternativas) {
                    viewModel.seleccionarAlternativa(estado.indiceSeleccionado)
                }
            },
            habilitado = estado.hayAlternativas
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = viewModel::volverAFormulario,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BordeSecundario),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Azul
            )
        ) {
            Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = Azul, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(9.dp))
            Text(text = "Volver a editar la búsqueda", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ChipConsulta(texto: String, onEditar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ChipFondo)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Azul, modifier = Modifier.size(17.dp))
            Text(text = texto, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        TextButton(onClick = onEditar) {
            Text(text = "Editar", color = Azul, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaResultado(
    alternativa: AlternativaToponimo,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (seleccionado) AzulClaro else Color.White)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = if (seleccionado) Azul else Borde,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (seleccionado) Azul else ChipFondo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Terrain,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else Azul,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = alternativa.nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (seleccionado) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Seleccionado",
                            tint = Azul,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = Placeholder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(text = alternativa.ubicacion, color = TextoSecundario, fontSize = 14.sp)
                Text(text = alternativa.descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
                Text(
                    text = "${alternativa.latitud}, ${alternativa.longitud}",
                    color = TextoPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --------------------------------------------------------------------------
// Paso 2 alt (frame 4): Previsualización en mapa
// --------------------------------------------------------------------------

@Composable
private fun PrevisualizacionToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    val alt = estado.alternativaSeleccionada ?: return

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Revisa la ubicación antes de crear el lugar", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Seleccionamos la alternativa más cercana a tu búsqueda. Confirma que el punto y el nombre coinciden con el lugar que quieres guardar.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(13.dp))

        ChipConsulta(
            texto = "Consulta: ${alt.nombre}",
            onEditar = { viewModel.volverAFormulario() }
        )
        Spacer(Modifier.height(13.dp))

        TarjetaFicha(
            nombre = alt.nombre,
            ubicacion = alt.ubicacion,
            descripcion = alt.descripcion,
            latitud = alt.latitud,
            longitud = alt.longitud
        )
        Spacer(Modifier.height(13.dp))

        MapaPrevio(
            latitud = alt.latitud,
            longitud = alt.longitud,
            altura = 188.dp
        )
        Spacer(Modifier.height(13.dp))

        AvisoInfo(
            titulo = "Antes de confirmar",
            cuerpo = "Si este punto no es el correcto, puedes volver a las alternativas y elegir otra opción."
        )

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError!!)
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = if (estado.guardando) "Guardando…" else "Confirmar lugar",
            icono = Icons.Filled.Check,
            onClick = viewModel::confirmar,
            habilitado = !estado.guardando
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = viewModel::volverAAlternativas,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BordeSecundario),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Azul
            )
        ) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null, tint = Azul, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(9.dp))
            Text(text = "Volver a las alternativas", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaFicha(
    nombre: String,
    ubicacion: String,
    descripcion: String,
    latitud: Double,
    longitud: Double
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Chip(color = AzulClaro) {
                Icon(imageVector = Icons.Filled.Terrain, contentDescription = null, tint = Azul, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(text = nombre, color = TextoPrimario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                if (ubicacion.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = ubicacion, color = TextoSecundario, fontSize = 12.sp)
                }
                if (descripcion.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

// --------------------------------------------------------------------------
// Paso 3 (frame 5): Detalle del lugar creado
// --------------------------------------------------------------------------

@Composable
private fun ExitoToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
    val alt = estado.alternativaSeleccionada
    val lugar = estado.lugarCreado

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Confirmación visual (check en círculo verde + símbolo marca)
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ExitoFondo),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ExitoTexto),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(text = "¡Lugar creado!", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Has confirmado el topónimo y ya puedes usarlo en tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))

        // Mini mapa con burbuja de coordenadas
        MapaPrevio(
            latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
            longitud = lugar?.longitud ?: alt?.longitud ?: 0.0,
            altura = 190.dp
        )
        Spacer(Modifier.height(16.dp))

        // Tarjeta "Datos guardados"
        TarjetaDatosGuardados(
            nombre = lugar?.nombre ?: alt?.nombre ?: "",
            ubicacion = alt?.ubicacion ?: "",
            latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
            longitud = lugar?.longitud ?: alt?.longitud ?: 0.0
        )
        Spacer(Modifier.height(12.dp))

        AvisoExito("La ubicación ya está guardada.")

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Añadir a una ruta",
            icono = Icons.Filled.Route,
            onClick = { /* TODO: navegar a HU18 */ }
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { viewModel.reiniciar(); onVolver() },
            modifier = Modifier.fillMaxWidth().height(40.dp)
        ) {
            Text(text = "Volver a lugares", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaDatosGuardados(
    nombre: String,
    ubicacion: String,
    latitud: Double,
    longitud: Double
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(13.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Navy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Filled.Terrain, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = ubicacion, color = TextoSecundario, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ExitoFondo)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = ExitoTexto, modifier = Modifier.size(12.dp))
                        Text(text = "Guardado", color = ExitoTexto, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Borde))
            Spacer(Modifier.height(10.dp))
            FilaDato("Topónimo oficial", ubicacion)
            Spacer(Modifier.height(8.dp))
            FilaDato("Coordenadas", "${latitud}, ${longitud}")
        }
    }
}

// --------------------------------------------------------------------------
// Piezas reutilizables
// --------------------------------------------------------------------------

@Composable
private fun Chip(color: Color, contenido: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Column(content = contenido)
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, color = TextoSecundario, fontSize = 12.sp)
        Text(text = valor, color = TextoPrimario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

/**
 * Representación estática del mapa (el mockup de Figma también es un dibujo
 * con manzanas y vías simuladas). Reproduce fondo, marcador y burbuja coords.
 */
@Composable
private fun MapaPrevio(latitud: Double, longitud: Double, altura: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura)
            .clip(RoundedCornerShape(18.dp))
            .background(FondoMapa)
            .border(1.dp, Borde, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Azul)
                .border(4.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = "Ubicación seleccionada",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.95f))
                .padding(horizontal = 11.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = null, tint = Azul, modifier = Modifier.size(13.dp))
            Text(text = "${latitud}, ${longitud}", color = TextoPrimario, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
