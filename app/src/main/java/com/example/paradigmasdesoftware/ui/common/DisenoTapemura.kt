package com.example.paradigmasdesoftware.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException

// --------------------------------------------------------------------------
// Tokens del diseño de Figma (drafts "HU-06", "HU-07" y "HU-08"). Son hex
// literales: los archivos de Figma no definen variables ni estilos.
// --------------------------------------------------------------------------

internal val Azul = Color(0xFF356AE6)
internal val AzulClaro = Color(0xFFE8F0FF)
internal val GrisClaro = Color(0xFFF0F4F8)
internal val Borde = Color(0xFFDDE3EA)
internal val BordeSecundario = Color(0xFFC9D2DE)
internal val TextoPrimario = Color(0xFF182230)
internal val TextoSecundario = Color(0xFF667085)
internal val Placeholder = Color(0xFF98A2B3)
internal val Rojo = Color(0xFFD14343)
internal val ExitoFondo = Color(0xFFE8F7F1)
internal val ExitoTexto = Color(0xFF16845B)
internal val AvisoFondo = Color(0xFFFFF8E6)
internal val AvisoIcono = Color(0xFFB7791F)
internal val FondoMapa = Color(0xFFEDF1E9)
internal val Navy = Color(0xFF102044)

// --------------------------------------------------------------------------
// Mensajes compartidos del dominio (misma semántica en todas las pantallas)
// --------------------------------------------------------------------------

internal const val MSG_SESION = "Debes iniciar sesión para continuar."
internal const val MSG_SIN_CONEXION = "No hay conexión con la base de datos. Inténtalo de nuevo."

/** Traduce las excepciones de dominio a un mensaje apto para la UI. */
internal fun mensajeDeError(error: Exception): String = when (error) {
    is SessionNotActiveException -> MSG_SESION
    is NoConnectionException -> MSG_SIN_CONEXION
    else -> "Se ha producido un error. Inténtalo de nuevo."
}

// --------------------------------------------------------------------------
// Componentes reutilizados por las pantallas del flujo de lugares
// --------------------------------------------------------------------------

/** Campo de texto con etiqueta obligatoria y estado de error (formato Figma). */
@Composable
internal fun CampoTexto(
    etiqueta: String,
    obligatorio: Boolean,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icono: ImageVector? = null,
    multilinea: Boolean = false,
    password: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text,
    accionTeclado: ImeAction = ImeAction.Next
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
            visualTransformation = if (password) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = accionTeclado),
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

/** Etiqueta de campo: texto en negrita y asterisco rojo si es obligatorio. */
@Composable
fun EtiquetaCampo(etiqueta: String, obligatorio: Boolean, enError: Boolean) {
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

/** Botón primario: azul, alto 54, radio 12, con icono opcional. */
@Composable
fun BotonPrimario(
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

/** Aviso informativo (fondo azul claro con icono de información). */
@Composable
fun AvisoInfo(titulo: String?, cuerpo: String) {
    ContenedorAviso(color = AzulClaro, icono = Icons.Filled.Info, tinteIcono = Azul) {
        if (titulo != null) {
            Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
        }
        Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Aviso de advertencia (fondo ámbar con icono de aviso). */
@Composable
fun AvisoAviso(titulo: String?, cuerpo: String) {
    ContenedorAviso(color = AvisoFondo, icono = Icons.Filled.Warning, tinteIcono = AvisoIcono) {
        if (titulo != null) {
            Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
        }
        Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Aviso de éxito (fondo verde claro con icono de verificación). */
@Composable
fun AvisoExito(cuerpo: String) {
    ContenedorAviso(color = ExitoFondo, icono = Icons.Filled.Check, tinteIcono = ExitoTexto) {
        Text(text = cuerpo, color = ExitoTexto, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

/** Contenedor común de los avisos: icono a la izquierda y texto a la derecha. */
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
