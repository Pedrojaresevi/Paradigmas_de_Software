package com.example.paradigmasdesoftware.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ============================================================================
// TARJETA DE MÉTODO REUTILIZABLE (Elegir método de alta - Figma HU-07 2:1121)
// ============================================================================

@Composable
fun TarjetaMetodo(
    icono: ImageVector,
    titulo: String,
    subtitulo: String?,
    descripcion: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo by animateColorAsState(
        targetValue = if (seleccionado) AzulClaro else Color.White,
        animationSpec = tween(200),
        label = "metodo_fondo"
    )
    val colorBorde by animateColorAsState(
        targetValue = if (seleccionado) Azul else Borde,
        animationSpec = tween(200),
        label = "metodo_borde"
    )
    val fondoIcono by animateColorAsState(
        targetValue = if (seleccionado) Azul else GrisClaro,
        animationSpec = tween(200),
        label = "metodo_icono_fondo"
    )
    val tinteIcono by animateColorAsState(
        targetValue = if (seleccionado) Color.White else Azul,
        animationSpec = tween(200),
        label = "metodo_icono_tinte"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = colorBorde,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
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
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = tinteIcono,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = titulo,
                        color = TextoPrimario,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (subtitulo != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ExitoFondo)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = subtitulo,
                                color = ExitoTexto,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = descripcion,
                    color = TextoSecundario,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            Icon(
                imageVector = if (seleccionado) Icons.Filled.CheckCircle else Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = if (seleccionado) Azul else Placeholder,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ============================================================================
// DROPDOWN EXPANDIBLE REUTILIZABLE (Provincia / Municipio - Figma HU-07 2:1054)
// ============================================================================

@Composable
fun SelectorExpandible(
    etiqueta: String?,
    valor: String,
    opciones: List<String>,
    onSeleccion: (String) -> Unit,
    placeholder: String = "Seleccionar",
    iconoIzquierda: ImageVector = Icons.Filled.Map,
    obligatorio: Boolean = false,
    habilitado: Boolean = true,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val hayValor = valor.isNotBlank()
    val textoMostrar = if (hayValor) valor else placeholder
    val colorBorde by animateColorAsState(
        targetValue = when {
            error != null -> Rojo
            expanded -> Azul
            else -> Borde
        },
        animationSpec = tween(180),
        label = "selector_borde"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (!etiqueta.isNullOrBlank()) {
            Text(
                text = buildAnnotatedString {
                    append(etiqueta)
                    if (obligatorio) {
                        append(" ")
                        withStyle(SpanStyle(color = Rojo)) { append("*") }
                    }
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (error != null) Rojo else TextoPrimario,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (habilitado) Color.White else GrisClaro)
                    .border(
                        width = if (expanded) 1.5.dp else 1.dp,
                        color = colorBorde,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = habilitado) { expanded = !expanded }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = iconoIzquierda,
                    contentDescription = null,
                    tint = if (hayValor && habilitado) Azul else Placeholder,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = textoMostrar,
                    color = if (hayValor && habilitado) TextoPrimario else Placeholder,
                    fontSize = 14.sp,
                    fontWeight = if (hayValor && habilitado) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = if (expanded) Azul else Placeholder,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(Color.White)
                    .heightIn(max = 280.dp)
            ) {
                if (hayValor) {
                    DropdownMenuItem(
                        text = { Text(text = "Limpiar selección", color = Rojo, fontSize = 14.sp) },
                        onClick = {
                            onSeleccion("")
                            expanded = false
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null,
                                tint = Rojo,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = opcion,
                                color = if (opcion == valor) Azul else TextoPrimario,
                                fontWeight = if (opcion == valor) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        },
                        onClick = {
                            onSeleccion(opcion)
                            expanded = false
                        },
                        trailingIcon = if (opcion == valor) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Azul,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null
                    )
                }
            }
        }

        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(text = error, color = Rojo, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

// ============================================================================
// CHIP DE CONSULTA REUTILIZABLE
// ============================================================================

@Composable
fun ChipConsulta(
    texto: String,
    onEditar: () -> Unit,
    onEliminar: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GrisClaro)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .animateContentSize(animationSpec = tween(200)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = Azul,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = texto,
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onEditar) {
                Text(text = "Editar", color = Azul, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            onEliminar?.let {
                TextButton(onClick = it) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Eliminar",
                        tint = Rojo,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// TARJETA DE RESULTADO REUTILIZABLE (Figma HU-07 2:972)
// ============================================================================

@Composable
fun TarjetaResultado(
    nombre: String,
    ubicacion: String,
    descripcion: String,
    latitud: Double,
    longitud: Double,
    seleccionado: Boolean,
    onClick: () -> Unit,
    mostrarCheck: Boolean = true,
    modifier: Modifier = Modifier
) {
    val fondo by animateColorAsState(
        targetValue = if (seleccionado) AzulClaro else Color.White,
        animationSpec = tween(200),
        label = "resultado_fondo"
    )
    val colorBorde by animateColorAsState(
        targetValue = if (seleccionado) Azul else Borde,
        animationSpec = tween(200),
        label = "resultado_borde"
    )
    val fondoIcono by animateColorAsState(
        targetValue = if (seleccionado) Azul else GrisClaro,
        animationSpec = tween(200),
        label = "resultado_icono_fondo"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(fondo)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = colorBorde,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
            .animateContentSize(animationSpec = tween(200)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(fondoIcono),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Terrain,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else Azul,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = nombre,
                        color = TextoPrimario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (seleccionado && mostrarCheck) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Seleccionado",
                            tint = Azul,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (!seleccionado) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = Placeholder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (ubicacion.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = ubicacion,
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (descripcion.isNotBlank()) {
                    Text(
                        text = descripcion,
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = String.format(Locale.US, "%.4f, %.4f", latitud, longitud),
                    color = TextoPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ============================================================================
// TARJETA FICHA REUTILIZABLE (Figma HU-07 2:888)
// ============================================================================

@Composable
fun TarjetaFicha(
    nombre: String,
    ubicacion: String,
    descripcion: String,
    latitud: Double,
    longitud: Double,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AzulClaro)
            .border(1.5.dp, Azul, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .animateContentSize(animationSpec = tween(200)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Azul),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Terrain,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombre,
                    color = TextoPrimario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (ubicacion.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = ubicacion,
                        color = TextoSecundario,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (descripcion.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = descripcion,
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = String.format(Locale.US, "%.4f, %.4f", latitud, longitud),
                    color = TextoPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Azul,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ============================================================================
// TARJETA DE DATOS GUARDADOS REUTILIZABLE
// ============================================================================

@Composable
fun TarjetaDatosGuardados(
    nombre: String,
    ubicacion: String,
    latitud: Double,
    longitud: Double,
    estado: String = "Guardado",
    colorEstado: Color = ExitoTexto,
    fondoEstado: Color = ExitoFondo,
    iconoEstado: ImageVector = Icons.Filled.Check,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(13.dp)
            .animateContentSize(animationSpec = tween(200)),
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
                    Icon(
                        imageVector = Icons.Filled.Terrain,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nombre,
                        color = TextoPrimario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ubicacion.ifBlank { "Lugar de interés" },
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(fondoEstado)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconoEstado,
                            contentDescription = null,
                            tint = colorEstado,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = estado,
                            color = colorEstado,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Borde))
            Spacer(Modifier.height(10.dp))
            if (ubicacion.isNotBlank()) {
                FilaDato("Topónimo oficial", ubicacion)
                Spacer(Modifier.height(8.dp))
            }
            FilaDato("Coordenadas", String.format(Locale.US, "%.4f, %.4f", latitud, longitud))
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = etiqueta, color = TextoSecundario, fontSize = 12.sp)
        Text(
            text = valor,
            color = TextoPrimario,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// ============================================================================
// AVISO REUTILIZABLE CON ANIMACIÓN
// ============================================================================

@Composable
fun AvisoAnimado(
    color: Color,
    icono: ImageVector,
    tinteIcono: Color,
    titulo: String? = null,
    cuerpo: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(250)) + slideInVertically(
            initialOffsetY = { -12 },
            animationSpec = tween(250)
        ),
        exit = fadeOut(animationSpec = tween(200)) + slideOutVertically(
            targetOffsetY = { -12 },
            animationSpec = tween(200)
        )
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(color)
                .padding(12.dp)
                .animateContentSize(animationSpec = tween(200)),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = tinteIcono,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                if (titulo != null) {
                    Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                }
                Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

// ============================================================================
// BOTÓN PRIMARIO REUTILIZABLE CON ANIMACIÓN
// ============================================================================

@Composable
fun BotonPrimarioAnimado(
    texto: String,
    onClick: () -> Unit,
    icono: ImageVector? = null,
    habilitado: Boolean = true,
    cargando: Boolean = false,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .animateContentSize(animationSpec = tween(200)),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Azul,
            contentColor = Color.White,
            disabledContainerColor = Azul.copy(alpha = 0.5f),
            disabledContentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (cargando) "Cargando…" else texto,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (cargando) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else if (icono != null) {
                Icon(imageVector = icono, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
