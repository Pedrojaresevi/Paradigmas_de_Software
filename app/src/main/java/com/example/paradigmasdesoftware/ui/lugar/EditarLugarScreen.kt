package com.example.paradigmasdesoftware.ui.lugar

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
// Tokens del diseño (hex literales del sistema Figma compartido)
// --------------------------------------------------------------------------

private val Borde = Color(0xFFDDE3EA)
private val Placeholder = Color(0xFF98A2B3)
private val AvisoFondo = Color(0xFFFFF8E6)
private val AvisoIcono = Color(0xFFB7791F)

/**
 * Pantalla de edición de un lugar de interés (HU10).
 *
 * Patrón MVVM: dibuja [EditarLugarUiState] y envía eventos a
 * [EditarLugarViewModel]. Reutiliza el mismo formato visual que
 * [AltaLugarScreen] (formulario → éxito) pero con datos pre-llenados.
 */
@Composable
fun EditarLugarScreen(
    viewModel: EditarLugarViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val pasoActual = if (estado.lugarGuardado) 3 else 1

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
            textoAccion = "Cancelar",
            contextoAccion = "Lugares",
            etiqueta = "EDITAR LUGAR",
            paso = pasoActual,
            onAccion = onVolver
        )
        Spacer(Modifier.height(12.dp))

        if (estado.lugarGuardado) {
            ExitoEdicion(estado, onVolver)
        } else {
            FormularioEdicion(estado, viewModel, onVolver)
        }
    }
}

// --------------------------------------------------------------------------
// Paso 1: Formulario de edición (pre-llenado)
// --------------------------------------------------------------------------

@Composable
private fun FormularioEdicion(
    estado: EditarLugarUiState,
    viewModel: EditarLugarViewModel,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Editar lugar", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Modifica los datos y guarda los cambios.",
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

        Text(text = "Coordenadas", color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                titulo = "No se puede guardar",
                cuerpo = "Corrige los campos indicados y vuelve a intentarlo."
            )
        }

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError!!)
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = if (estado.guardando) "Guardando…" else "Guardar cambios",
            icono = Icons.Filled.Check,
            onClick = viewModel::guardar,
            habilitado = estado.formularioValido && !estado.guardando
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Text(text = "Cancelar", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// --------------------------------------------------------------------------
// Paso 2 (3): Confirmación de éxito
// --------------------------------------------------------------------------

@Composable
private fun ExitoEdicion(
    estado: EditarLugarUiState,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Check animado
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
            text = "¡Cambios guardados!",
            color = TextoPrimario,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Los datos del lugar se han actualizado correctamente.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))

        // Mini mapa con coordenadas actualizadas
        MapaPrevio(
            latitud = estado.latitud,
            longitud = estado.longitud,
            altura = 190.dp
        )
        Spacer(Modifier.height(16.dp))

        TarjetaDatosEditados(
            nombre = estado.nombre,
            latitud = estado.latitud,
            longitud = estado.longitud
        )
        Spacer(Modifier.height(12.dp))

        AvisoExito("La modificación ya está guardada.")

        Spacer(Modifier.height(16.dp))
        TextButton(
            onClick = { onVolver() },
            modifier = Modifier.fillMaxWidth().height(40.dp)
        ) {
            Text(text = "Volver a lugares", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TarjetaDatosEditados(nombre: String, latitud: String, longitud: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(14.dp)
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
                        imageVector = Icons.Filled.Place,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = nombre, color = TextoPrimario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Lugar de interés", color = TextoSecundario, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ExitoFondo)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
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
                            text = "Actualizado",
                            color = ExitoTexto,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Borde))
            Spacer(Modifier.height(10.dp))
            FilaDato("Latitud", latitud)
            Spacer(Modifier.height(8.dp))
            FilaDato("Longitud", longitud)
        }
    }
}

// --------------------------------------------------------------------------
// Piezas reutilizables (mismo estilo que AltaLugarScreen)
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
                { Text(text = placeholder, color = Placeholder, fontSize = 15.sp) }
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
            Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
        }
        Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun AvisoAviso(titulo: String?, cuerpo: String) {
    ContenedorAviso(color = AvisoFondo, icono = Icons.Filled.Warning, tinteIcono = AvisoIcono) {
        if (titulo != null) {
            Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
 * Representación estática del mapa (placeholder visual).
 */
@Composable
private fun MapaPrevio(latitud: String, longitud: String, altura: androidx.compose.ui.unit.Dp) {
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
                contentDescription = "Ubicación",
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
            Text(text = "$latitud, $longitud", color = TextoPrimario, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
