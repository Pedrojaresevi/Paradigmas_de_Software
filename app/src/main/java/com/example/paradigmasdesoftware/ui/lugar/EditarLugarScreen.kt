package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.MapaEstatico
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.Rojo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import java.util.Locale

// --------------------------------------------------------------------------
// Tokens del diseño (hex literales del sistema Figma HU-10)
// --------------------------------------------------------------------------

private val Borde = Color(0xFFDDE3EA)
private val Placeholder = Color(0xFF98A2B3)
private val AvisoFondo = Color(0xFFFFF7E6)
private val AvisoIcono = Color(0xFFB7791F)

/**
 * Pantalla de edición de un lugar de interés (HU10).
 *
 * Patrón MVVM: dibuja [EditarLugarUiState] y envía eventos a [EditarLugarViewModel].
 * Flujo fiel a Figma en 3 pasos:
 *  - Paso 1 de 3 ([PasoEdicion.FORMULARIO], Figma 1:237): formulario pre-llenado.
 *  - Paso 2 de 3 ([PasoEdicion.REVISION_UBICACION], Figma 1:84): revisión de la nueva
 *    ubicación con mapa dinámico real [MapaEstatico].
 *  - Paso 3 de 3 ([PasoEdicion.EXITO], Figma 1:2): confirmación de lugar actualizado.
 */
@Composable
fun EditarLugarScreen(
    viewModel: EditarLugarViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()

    val onVolverCabecera: () -> Unit = when (estado.paso) {
        PasoEdicion.FORMULARIO -> onVolver
        PasoEdicion.REVISION_UBICACION -> viewModel::volverAEditar
        PasoEdicion.EXITO -> onVolver
    }
    val textoAccionCabecera = when (estado.paso) {
        PasoEdicion.FORMULARIO -> "Cancelar"
        PasoEdicion.REVISION_UBICACION -> "Cancelar"
        PasoEdicion.EXITO -> "Guardado"
    }
    val contextoCabecera = when (estado.paso) {
        PasoEdicion.FORMULARIO -> "Editar lugar"
        PasoEdicion.REVISION_UBICACION -> "Revisar ubicación"
        PasoEdicion.EXITO -> "Lugar actualizado"
    }
    val onAccionCabecera: (() -> Unit)? = if (estado.paso == PasoEdicion.EXITO) null else onVolver

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolverCabecera,
            textoAccion = textoAccionCabecera,
            contextoAccion = contextoCabecera,
            etiqueta = "EDITAR LUGAR",
            paso = estado.paso.numero,
            onAccion = onAccionCabecera,
            totalPasos = 3
        )
        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = estado.paso,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "transicion_editar_lugar"
        ) { pasoActual ->
            when (pasoActual) {
                PasoEdicion.FORMULARIO -> FormularioEdicion(estado, viewModel, onVolver)
                PasoEdicion.REVISION_UBICACION -> RevisionUbicacionEdicion(estado, viewModel)
                PasoEdicion.EXITO -> ExitoEdicion(estado, onVolver)
            }
        }
    }
}

// --------------------------------------------------------------------------
// Paso 1 de 3: Formulario de edición (Figma 1:237)
// --------------------------------------------------------------------------

@Composable
private fun FormularioEdicion(
    estado: EditarLugarUiState,
    viewModel: EditarLugarViewModel,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Actualiza los datos",
            color = TextoPrimario,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Modifica la información actual del lugar.",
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
            icono = Icons.Filled.Place,
            ayuda = "Así aparecerá en tus rutas."
        )
        Spacer(Modifier.height(11.dp))

        CampoTexto(
            etiqueta = "Descripción (opcional)",
            obligatorio = false,
            valor = estado.descripcion,
            onCambio = { nuevo -> if (nuevo.length <= 180) viewModel.onDescripcionChange(nuevo) },
            error = null,
            placeholder = "Añade una nota para reconocerlo",
            multilinea = true,
            ayuda = "${estado.descripcion.length} de 180 caracteres"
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

        if (estado.hayCambios) {
            AvisoAviso(
                titulo = "Cambios sin guardar",
                cuerpo = "Revisa la nueva ubicación antes de confirmar para aplicar los cambios."
            )
        } else {
            AvisoInfo(
                titulo = "¿Dónde encuentro las coordenadas?",
                cuerpo = "Mantén pulsado un punto en tu aplicación de mapas y copia los dos números."
            )
        }

        if (estado.hayErroresDeCampo) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(
                titulo = "No se puede continuar",
                cuerpo = "Corrige los campos indicados y vuelve a intentarlo."
            )
        }

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError)
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Revisar ubicación",
            icono = Icons.Filled.ArrowForward,
            onClick = viewModel::revisarUbicacion,
            habilitado = estado.formularioValido
        )
        Spacer(Modifier.height(8.dp))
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

// --------------------------------------------------------------------------
// Paso 2 de 3: Revisión de la nueva ubicación (Figma 1:84)
// --------------------------------------------------------------------------

@Composable
private fun RevisionUbicacionEdicion(
    estado: EditarLugarUiState,
    viewModel: EditarLugarViewModel
) {
    val nuevaLat = estado.latitud.trim().toDoubleOrNull() ?: 0.0
    val nuevaLon = estado.longitud.trim().toDoubleOrNull() ?: 0.0

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Introducción (Figma 1:107)
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "Confirma la ubicación",
                color = TextoPrimario,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Comprueba el nuevo punto antes de guardar.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        // Mapa dinámico real con las nuevas coordenadas (Figma 1:110, 220dp)
        MapaEstatico(
            latitud = nuevaLat,
            longitud = nuevaLon,
            altura = 220.dp,
            zoom = 14
        )

        // Leyenda de ubicación (Figma 1:134)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (estado.ubicacionModificada) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Placeholder)
                    )
                    Text(
                        text = "Anterior",
                        color = TextoSecundario,
                        fontSize = 11.sp
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Azul)
                )
                Text(
                    text = "Nueva ubicación",
                    color = TextoPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Tarjeta con los nuevos datos del lugar
        TarjetaResumenRevision(estado = estado, nuevaLat = nuevaLat, nuevaLon = nuevaLon)

        // Aviso informativo (Figma 1:162)
        AvisoAviso(
            titulo = "Revisa los cambios antes de guardar",
            cuerpo = "Al confirmar, la nueva ubicación y los datos editados sustituirán a la información anterior."
        )

        if (estado.mensajeError != null) {
            AvisoAviso(titulo = "No se pudo guardar", cuerpo = estado.mensajeError)
        }

        Spacer(Modifier.height(4.dp))

        // Acciones (Figma 1:167)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonPrimario(
                texto = if (estado.guardando) "Guardando…" else "Confirmar cambios",
                icono = Icons.Filled.Check,
                onClick = viewModel::guardar,
                habilitado = estado.formularioValido && !estado.guardando
            )
            OutlinedButton(
                onClick = viewModel::volverAEditar,
                enabled = !estado.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Borde),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Azul
                )
            ) {
                Text(
                    text = "Volver a editar",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(9.dp))
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TarjetaResumenRevision(
    estado: EditarLugarUiState,
    nuevaLat: Double,
    nuevaLon: Double
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(13.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = estado.nombre.trim(),
                        color = TextoPrimario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = estado.descripcion.ifBlank { "Lugar de interés" },
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(AvisoFondo)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Por confirmar",
                        color = AvisoIcono,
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
            FilaDato(
                etiqueta = "Nuevas coordenadas",
                valor = String.format(Locale.US, "%.4f, %.4f", nuevaLat, nuevaLon)
            )
            estado.lugarOriginal?.let { original ->
                if (estado.ubicacionModificada) {
                    Spacer(Modifier.height(6.dp))
                    FilaDato(
                        etiqueta = "Ubicación anterior",
                        valor = String.format(
                            Locale.US,
                            "%.4f, %.4f",
                            original.latitud,
                            original.longitud
                        )
                    )
                }
            }
        }
    }
}

// --------------------------------------------------------------------------
// Paso 3 de 3: Confirmación de lugar actualizado (Figma 1:2)
// --------------------------------------------------------------------------

@Composable
private fun ExitoEdicion(
    estado: EditarLugarUiState,
    onVolver: () -> Unit
) {
    val lat = estado.latitud.trim().toDoubleOrNull() ?: 0.0
    val lon = estado.longitud.trim().toDoubleOrNull() ?: 0.0

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Confirmación visual (Figma 1:25)
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(ExitoFondo),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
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
        Spacer(Modifier.height(14.dp))
        Text(
            text = "¡Cambios guardados!",
            color = TextoPrimario,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "${estado.nombre.trim()} ya muestra la nueva información.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(14.dp))

        // Mini mapa dinámico real con coordenadas actualizadas (Figma 1:31, 170dp)
        MapaEstatico(
            latitud = lat,
            longitud = lon,
            altura = 170.dp,
            zoom = 14
        )
        Spacer(Modifier.height(14.dp))

        TarjetaDatosEditados(
            nombre = estado.nombre.trim(),
            descripcion = estado.descripcion,
            latitud = String.format(Locale.US, "%.4f", lat),
            longitud = String.format(Locale.US, "%.4f", lon)
        )
        Spacer(Modifier.height(12.dp))

        // Aviso de éxito (Figma 1:73)
        ContenedorAviso(color = ExitoFondo, icono = Icons.Filled.Check, tinteIcono = ExitoTexto) {
            Text(
                text = "Lugar actualizado",
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "La nueva información ya está guardada en tus lugares de interés.",
                color = ExitoTexto,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = "Volver a lugares",
            icono = Icons.Filled.Check,
            onClick = onVolver
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaDatosEditados(
    nombre: String,
    descripcion: String,
    latitud: String,
    longitud: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(12.dp))
            .padding(13.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = nombre,
                        color = TextoPrimario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = descripcion.ifBlank { "Lugar de interés" },
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Borde)
            )
            Spacer(Modifier.height(10.dp))
            FilaDato("Latitud", latitud)
            Spacer(Modifier.height(8.dp))
            FilaDato("Longitud", longitud)
        }
    }
}

// --------------------------------------------------------------------------
// Piezas reutilizables (mismo estilo que AltaLugarScreen / Figma HU-10)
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
    multilinea: Boolean = false,
    ayuda: String? = null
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
            Spacer(Modifier.height(5.dp))
            Text(text = error, color = Rojo, fontSize = 12.sp, lineHeight = 16.sp)
        } else if (ayuda != null) {
            Spacer(Modifier.height(4.dp))
            Text(text = ayuda, color = Placeholder, fontSize = 11.sp, lineHeight = 15.sp)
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
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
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
