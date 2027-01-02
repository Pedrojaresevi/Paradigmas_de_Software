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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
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

// --------------------------------------------------------------------------
// Tokens del diseño de Figma (draft "HU-06"). Son hex literales: el archivo
// de Figma no define variables ni estilos compartidos.
// --------------------------------------------------------------------------

private val Azul = Color(0xFF356AE6)
private val AzulClaro = Color(0xFFE8F0FF)
private val GrisClaro = Color(0xFFF0F4F8)
private val Borde = Color(0xFFDDE3EA)
private val BordeSecundario = Color(0xFFC9D2DE)
private val TextoPrimario = Color(0xFF182230)
private val TextoSecundario = Color(0xFF667085)
private val Placeholder = Color(0xFF98A2B3)
private val Rojo = Color(0xFFD14343)
private val ExitoFondo = Color(0xFFE8F7F1)
private val ExitoTexto = Color(0xFF16845B)
private val AvisoFondo = Color(0xFFFFF8E6)
private val AvisoIcono = Color(0xFFB7791F)
private val FondoMapa = Color(0xFFEDF1E9)
private val Navy = Color(0xFF102044)

/**
 * Pantalla de alta de un lugar de interés por coordenadas (HU06).
 *
 * Patrón MVVM: este composable solo dibuja [AltaLugarUiState] y envía eventos
 * a [AltaLugarViewModel]; no contiene reglas de negocio. Reproduce los tres
 * pasos del diseño de Figma (formulario → previsualización → éxito) con el
 * estado de error de validación de coordenadas.
 *
 * Omisiones deliberadas (mínimo viable): el mapa es una representación estática
 * (el mockup de Figma también es un dibujo, no cartografía real), no se pinta
 * la barra de estado iOS del mockup y se usa la tipografía del sistema en lugar
 * de Inter, que no está incluida en el proyecto.
 */
@Composable
fun AltaLugarScreen(
    viewModel: AltaLugarViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val pasoActual = when (estado.paso) {
        PasoAltaLugar.FORMULARIO -> 1
        PasoAltaLugar.PREVISUALIZACION -> 2
        PasoAltaLugar.EXITO -> 3
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraAlta(paso = pasoActual, onVolver = onVolver)
        Spacer(Modifier.height(12.dp))

        when (estado.paso) {
            PasoAltaLugar.FORMULARIO -> FormularioAlta(estado, viewModel, onVolver)
            PasoAltaLugar.PREVISUALIZACION -> PrevisualizacionAlta(estado, viewModel)
            PasoAltaLugar.EXITO -> ExitoAlta(estado, viewModel, onVolver)
        }
    }
}

// --------------------------------------------------------------------------
// Cabecera común: volver, "Cancelar / Lugares" y el indicador "Paso X de 3"
// --------------------------------------------------------------------------

@Composable
private fun CabeceraAlta(paso: Int, onVolver: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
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
                text = "Cancelar",
                color = Azul,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(text = "Lugares", color = TextoSecundario, fontSize = 11.sp)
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
            text = "Paso $paso de 3",
            color = Azul,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth().height(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { indice ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (indice < paso) Azul else Borde)
            )
        }
    }
}

// --------------------------------------------------------------------------
// Paso 1: formulario
// --------------------------------------------------------------------------

@Composable
private fun FormularioAlta(
    estado: AltaLugarUiState,
    viewModel: AltaLugarViewModel,
    onVolver: () -> Unit
) {
    Text(
        text = "Nuevo lugar",
        color = TextoPrimario,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(5.dp))
    Text(
        text = "Añade sus datos y localízalo con coordenadas.",
        color = TextoSecundario,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = buildAnnotatedString {
            append("Los campos marcados con ")
            withStyle(SpanStyle(color = Rojo)) { append("*") }
            append(" son obligatorios.")
        },
        color = TextoSecundario,
        fontSize = 12.sp
    )
    Spacer(Modifier.height(12.dp))

    CampoTexto(
        etiqueta = "Nombre",
        obligatorio = true,
        valor = estado.nombre,
        onCambio = viewModel::onNombreChange,
        error = estado.errorNombre,
        placeholder = "Ej. Universidad",
        icono = Icons.Filled.Place
    )
    Spacer(Modifier.height(11.dp))

    CampoTexto(
        etiqueta = "Descripción (opcional)",
        obligatorio = false,
        valor = estado.descripcion,
        onCambio = viewModel::onDescripcionChange,
        error = null,
        placeholder = "Añade una nota para reconocerlo",
        multilinea = true
    )
    Spacer(Modifier.height(11.dp))

    Text(
        text = "Coordenadas",
        color = TextoPrimario,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoCoordenada(
            etiqueta = "Latitud",
            valor = estado.latitud,
            onCambio = viewModel::onLatitudChange,
            error = estado.errorLatitud,
            modifier = Modifier.weight(1f)
        )
        CampoCoordenada(
            etiqueta = "Longitud",
            valor = estado.longitud,
            onCambio = viewModel::onLongitudChange,
            error = estado.errorLongitud,
            modifier = Modifier.weight(1f)
        )
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Usa grados decimales: latitud entre −90 y 90, longitud entre " +
            "−180 y 180. Ejemplo: 40.4168, −3.7038.",
        color = TextoSecundario,
        fontSize = 12.sp,
        lineHeight = 17.sp
    )
    Spacer(Modifier.height(12.dp))

    AvisoInfo(
        titulo = "¿Dónde encuentro las coordenadas?",
        cuerpo = "Mantén pulsado un punto en tu aplicación de mapas y copia los dos números."
    )

    if (estado.hayErroresDeCampo) {
        Spacer(Modifier.height(12.dp))
        AvisoAviso(
            titulo = "No podemos mostrar la ubicación",
            cuerpo = "Corrige los campos indicados y vuelve a intentarlo."
        )
    }

    if (estado.errorGeneral != null) {
        Spacer(Modifier.height(12.dp))
        AvisoAviso(titulo = null, cuerpo = estado.errorGeneral!!)
    }

    Spacer(Modifier.height(16.dp))
    BotonPrimario(
        texto = "Previsualizar ubicación",
        icono = Icons.Filled.ArrowForward,
        onClick = viewModel::previsualizar
    )
    Spacer(Modifier.height(8.dp))
    TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().height(40.dp)) {
        Text(
            text = "Cancelar",
            color = TextoSecundario,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// --------------------------------------------------------------------------
// Paso 2: previsualización de la ubicación
// --------------------------------------------------------------------------

@Composable
private fun PrevisualizacionAlta(estado: AltaLugarUiState, viewModel: AltaLugarViewModel) {
    Text(
        text = "Confirma la ubicación",
        color = TextoPrimario,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(5.dp))
    Text(
        text = "Comprueba que el marcador está en el punto correcto.",
        color = TextoSecundario,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    Spacer(Modifier.height(13.dp))

    MapaPrevio(
        latitud = estado.latitud,
        longitud = estado.longitud,
        altura = 310.dp
    )
    Spacer(Modifier.height(13.dp))

    Tarjeta {
        Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Chip(color = AzulClaro) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = estado.nombre,
                    color = TextoPrimario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (estado.descripcion.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = estado.descripcion,
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(13.dp))

    AvisoInfo(
        titulo = null,
        cuerpo = "La ubicación se guardará exactamente en estas coordenadas."
    )

    if (estado.errorGeneral != null) {
        Spacer(Modifier.height(12.dp))
        AvisoAviso(titulo = null, cuerpo = estado.errorGeneral!!)
    }

    Spacer(Modifier.height(16.dp))
    BotonPrimario(
        texto = if (estado.guardando) "Guardando…" else "Confirmar y crear lugar",
        icono = Icons.Filled.Check,
        onClick = viewModel::confirmar,
        habilitado = !estado.guardando
    )
    Spacer(Modifier.height(8.dp))
    OutlinedButton(
        onClick = viewModel::volverAlFormulario,
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BordeSecundario),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Azul
        )
    ) {
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = null,
            tint = Azul,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.size(9.dp))
        Text(
            text = "Editar coordenadas",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// --------------------------------------------------------------------------
// Paso 3: confirmación de éxito
// --------------------------------------------------------------------------

@Composable
private fun ExitoAlta(
    estado: AltaLugarUiState,
    viewModel: AltaLugarViewModel,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ExitoFondo),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(ExitoTexto),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "¡Lugar creado!",
            color = TextoPrimario,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Ya puedes usar este punto de interés en tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }

    Spacer(Modifier.height(16.dp))
    MapaPrevio(
        latitud = estado.lugarCreado?.latitud?.toString() ?: estado.latitud,
        longitud = estado.lugarCreado?.longitud?.toString() ?: estado.longitud,
        altura = 190.dp
    )
    Spacer(Modifier.height(16.dp))

    Tarjeta {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Navy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = estado.lugarCreado?.nombre ?: estado.nombre,
                    color = TextoPrimario,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = "Lugar de interés", color = TextoSecundario, fontSize = 11.sp)
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ExitoFondo)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = ExitoTexto,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Guardado",
                    color = ExitoTexto,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Borde)
        )
        Spacer(Modifier.height(10.dp))

        FilaDato("Latitud", estado.lugarCreado?.latitud?.toString() ?: estado.latitud)
        Spacer(Modifier.height(8.dp))
        FilaDato("Longitud", estado.lugarCreado?.longitud?.toString() ?: estado.longitud)
    }

    Spacer(Modifier.height(12.dp))
    AvisoExito("La ubicación ya está guardada.")

    Spacer(Modifier.height(16.dp))
    TextButton(
        onClick = {
            viewModel.reiniciar()
            onVolver()
        },
        modifier = Modifier.fillMaxWidth().height(40.dp)
    ) {
        Text(
            text = "Volver a lugares",
            color = TextoSecundario,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// --------------------------------------------------------------------------
// Piezas reutilizables
// --------------------------------------------------------------------------

@Composable
private fun CampoTexto(
    etiqueta: String,
    obligatorio: Boolean,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icono: ImageVector? = null,
    multilinea: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        EtiquetaCampo(etiqueta = etiqueta, obligatorio = obligatorio, enError = error != null)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            singleLine = !multilinea,
            minLines = if (multilinea) 3 else 1,
            placeholder = if (placeholder.isEmpty()) null else {
                {
                    Text(text = placeholder, color = Placeholder, fontSize = 15.sp)
                }
            },
            leadingIcon = icono?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = Placeholder,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            trailingIcon = if (error == null) null else {
                {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Rojo,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            isError = error != null,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Azul,
                unfocusedBorderColor = Borde,
                errorBorderColor = Rojo,
                focusedTextColor = TextoPrimario,
                unfocusedTextColor = TextoPrimario,
                cursorColor = Azul
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 15.sp,
                color = TextoPrimario
            )
        )
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(text = error, color = Rojo, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun CampoCoordenada(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier
) {
    CampoTexto(
        etiqueta = etiqueta,
        obligatorio = true,
        valor = valor,
        onCambio = onCambio,
        error = error,
        modifier = modifier
    )
}

@Composable
private fun EtiquetaCampo(etiqueta: String, obligatorio: Boolean, enError: Boolean) {
    val color = if (enError) Rojo else TextoPrimario
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = color)) { append(etiqueta) }
            if (obligatorio) {
                append(" ")
                withStyle(SpanStyle(color = Rojo)) { append("*") }
            }
        },
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun AvisoInfo(titulo: String?, cuerpo: String) {
    ContenedorAviso(color = AzulClaro, icono = Icons.Filled.Info, tinteIcono = Azul) {
        if (titulo != null) {
            Text(
                text = titulo,
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
        }
        Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun AvisoAviso(titulo: String?, cuerpo: String) {
    ContenedorAviso(color = AvisoFondo, icono = Icons.Filled.Warning, tinteIcono = AvisoIcono) {
        if (titulo != null) {
            Text(
                text = titulo,
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
        }
        Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun AvisoExito(cuerpo: String) {
    ContenedorAviso(color = ExitoFondo, icono = Icons.Filled.Check, tinteIcono = ExitoTexto) {
        Text(text = cuerpo, color = ExitoTexto, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun ContenedorAviso(
    color: Color,
    icono: ImageVector,
    tinteIcono: Color,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = tinteIcono,
            modifier = Modifier.size(18.dp)
        )
        Column(content = contenido)
    }
}

@Composable
private fun BotonPrimario(
    texto: String,
    onClick: () -> Unit,
    icono: ImageVector? = null,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Azul,
            contentColor = Color.White,
            disabledContainerColor = Azul.copy(alpha = 0.5f),
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (icono != null) {
                Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun Tarjeta(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(14.dp),
        content = contenido
    )
}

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
        Text(
            text = valor,
            color = TextoPrimario,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Representación estática del mapa: el mockup de Figma también es un dibujo
 * (manzanas y vías simuladas), así que aquí se reproduce el fondo y el
 * marcador con las coordenadas elegidas por el usuario.
 */
@Composable
private fun MapaPrevio(latitud: String, longitud: String, altura: Dp) {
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
                .size(48.dp)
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
            Icon(
                imageVector = Icons.Filled.Place,
                contentDescription = null,
                tint = Azul,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = "$latitud, $longitud",
                color = TextoPrimario,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
