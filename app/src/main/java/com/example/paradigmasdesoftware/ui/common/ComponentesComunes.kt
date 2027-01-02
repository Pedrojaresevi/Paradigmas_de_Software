@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.paradigmasdesoftware.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.Borde
import com.example.paradigmasdesoftware.ui.common.BordeSecundario
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.Placeholder
import com.example.paradigmasdesoftware.ui.common.Rojo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario

// ============================================================================
// TARJETA DE MÉTODO REUTILIZABLE (Elegir método de alta)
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (seleccionado) AzulClaro else Color.White)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = if (seleccionado) Azul else Borde,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
            .fillMaxWidth()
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
                    .background(if (seleccionado) Azul else GrisClaro)
                    .animateContentSize(animationSpec = tween(200)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else TextoPrimario,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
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
                                .animateContentSize(animationSpec = tween(150))
                        ) {
                            Text(text = subtitulo, color = Azul, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(text = descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
            }
            AnimatedVisibility(visible = !seleccionado) {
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

// ============================================================================
// DROPDOWN EXPANDIBLE REUTILIZABLE (Provincia / Municipio)
// ============================================================================

@Composable
fun SelectorExpandible(
    etiqueta: String,
    valor: String,
    opciones: List<String>,
    onSeleccion: (String) -> Unit,
    placeholder: String = "Seleccionar",
    icono: ImageVector = Icons.Filled.ArrowDropDown,
    obligatorio: Boolean = false,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val textoMostrar = if (valor.isBlank()) placeholder else valor

    Column(modifier = modifier.fillMaxWidth()) {
        // Etiqueta
        Text(
            text = buildAnnotatedString {
                append(etiqueta)
                if (obligatorio) {
                    append(" ")
                    withStyle(androidx.compose.ui.text.SpanStyle(color = Rojo)) { append("*") }
                }
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (error != null) Rojo else TextoPrimario
        )
        Spacer(Modifier.height(6.dp))

        // Dropdown simple sin APIs experimentales
        val expanded = remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            // Botón principal del dropdown
            androidx.compose.material3.OutlinedTextField(
                value = if (valor.isBlank()) placeholder else valor,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = { Text(text = etiqueta, color = Placeholder, fontSize = 15.sp) },
                leadingIcon = { Icon(imageVector = Icons.Filled.Map, contentDescription = null, tint = Placeholder, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (!expanded.value) {
                        Icon(imageVector = Icons.Filled.ExpandMore, contentDescription = null, tint = Placeholder, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(imageVector = Icons.Filled.ExpandLess, contentDescription = null, tint = Azul, modifier = Modifier.size(20.dp))
                    }
                },
                isError = error != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = tween(200))
            )
            
            // Dropdown menu simple
            androidx.compose.material3.DropdownMenu(
                expanded = expanded.value,
                onDismissRequest = { expanded.value = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(text = opcion, fontSize = 14.sp) },
                        onClick = {
                            onSeleccion(opcion)
                            expanded.value = false
                        },
                        leadingIcon = { if (opcion == valor) Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Azul, modifier = Modifier.size(20.dp)) }
                    )
                }
                if (valor.isNotBlank()) {
                    DropdownMenuItem(
                        text = { Text(text = "Limpiar", color = Rojo, fontSize = 14.sp) },
                        onClick = {
                            onSeleccion("")
                            expanded.value = false
                        },
                        leadingIcon = { Icon(imageVector = Icons.Filled.Close, contentDescription = null, tint = Rojo, modifier = Modifier.size(20.dp)) }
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
            .background(Color(0xFFF0F4F8))
            .padding(12.dp)
            .animateContentSize(animationSpec = tween(200)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Azul, modifier = Modifier.size(17.dp))
            Text(text = texto, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onEditar) {
                Text(text = "Editar", color = Azul, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            onEliminar?.let {
                TextButton(onClick = it) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Eliminar", tint = com.example.paradigmasdesoftware.ui.common.Rojo, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ============================================================================
// TARJETA DE RESULTADO REUTILIZABLE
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (seleccionado) AzulClaro else Color.White)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = if (seleccionado) Azul else Borde,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
            .fillMaxWidth()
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
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (seleccionado) Azul else Color(0xFFF0F4F8))
                    .animateContentSize(animationSpec = tween(200)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Terrain,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else Azul,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    if (seleccionado && mostrarCheck) {
                        Icon(imageVector = Icons.Filled.Check, contentDescription = "Seleccionado", tint = Azul, modifier = Modifier.size(20.dp))
                    } else if (!seleccionado) {
                        Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = null, tint = Placeholder, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(text = ubicacion, color = TextoSecundario, fontSize = 14.sp)
                Text(text = descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
                Text(text = "${latitud}, ${longitud}", color = TextoPrimario, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ============================================================================
// TARJETA FICHA REUTILIZABLE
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
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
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
                    .background(AzulClaro),
                contentAlignment = Alignment.Center
            ) {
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
    colorEstado: Color = com.example.paradigmasdesoftware.ui.common.ExitoTexto,
    fondoEstado: Color = com.example.paradigmasdesoftware.ui.common.ExitoFondo,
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
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(com.example.paradigmasdesoftware.ui.common.Navy),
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
                        .background(fondoEstado)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .animateContentSize(animationSpec = tween(200))
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = iconoEstado, contentDescription = null, tint = colorEstado, modifier = Modifier.size(12.dp))
                        Text(text = estado, color = colorEstado, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
        enter = androidx.compose.animation.fadeIn(animationSpec = tween(300)) + androidx.compose.animation.slideInVertically(
            initialOffsetY = { -20 },
            animationSpec = tween(300)
        ),
        exit = androidx.compose.animation.fadeOut(animationSpec = tween(200)) + androidx.compose.animation.slideOutVertically(
            targetOffsetY = { -20 },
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icono, contentDescription = null, tint = tinteIcono, modifier = Modifier.size(18.dp))
            Column {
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
    val textoFinal = if (cargando) "Cargando…" else texto
    val iconoFinal = if (cargando) Icons.Filled.Refresh else icono

    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .animateContentSize(animationSpec = tween(200)),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = Azul,
            contentColor = Color.White,
            disabledContainerColor = Azul.copy(alpha = 0.5f),
            disabledContentColor = Color.White
        ),
        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = textoFinal, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (cargando) {
                androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
            } else if (iconoFinal != null) {
                AnimatedVisibility(visible = iconoFinal != null) {
                    Icon(imageVector = iconoFinal, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
