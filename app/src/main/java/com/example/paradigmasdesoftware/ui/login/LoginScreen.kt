package com.example.paradigmasdesoftware.ui.autenticacion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulPrimario = Color(0xFF2F63E8)
private val AzulFondo = Color(0xFFEDF2FE)
private val MarinoFondo = Color(0xFF132544)
private val GrisCampo = Color(0xFFF4F7FC)
private val GrisBorde = Color(0xFFE2E8F0)
private val TextoPrincipal = Color(0xFF162033)
private val TextoSecundario = Color(0xFF64748B)
private val TextoSugerencia = Color(0xFF94A3B8)
private val RojoError = Color(0xFFD9383A)
private val RojoFondo = Color(0xFFFEEFEF)
private val RojoBorde = Color(0xFFF6C6C6)

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onSesionIniciada: () -> Unit = {},
    onIrARegistro: () -> Unit = {}
) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(estado.correoAutenticado) {
        if (estado.correoAutenticado != null) {
            viewModel.reiniciar()
            onSesionIniciada()
        }
    }

    LoginContent(
        estado = estado,
        onCorreoChange = viewModel::cambiarCorreo,
        onClaveChange = viewModel::cambiarClave,
        onAlternarClaveVisible = viewModel::alternarClaveVisible,
        onAccederClick = viewModel::acceder,
        onIrARegistro = onIrARegistro
    )
}

@Composable
private fun LoginContent(
    estado: LoginUiState,
    onCorreoChange: (String) -> Unit,
    onClaveChange: (String) -> Unit,
    onAlternarClaveVisible: () -> Unit,
    onAccederClick: () -> Unit,
    onIrARegistro: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MarcaNexo()
            Surface(shape = RoundedCornerShape(50), color = AzulFondo) {
                Text(
                    text = "Acceso",
                    color = AzulPrimario,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Tarjeta de bienvenida coherente con el estilo de cuenta
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MarinoFondo
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
                Text(
                    text = "Bienvenido de nuevo",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Inicia sesión para consultar tus rutas, ubicaciones guardadas y vehículos.",
                    color = Color(0xFFB8C6DE),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (estado.errorGeneral != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RojoFondo,
                border = BorderStroke(1.dp, RojoBorde)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlifoAlerta(color = RojoError)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = estado.errorGeneral,
                        color = RojoError,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = "Correo electrónico",
            color = TextoPrincipal,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = estado.correo,
            onValueChange = onCorreoChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !estado.procesando,
            singleLine = true,
            isError = estado.errorCorreo != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            leadingIcon = {
                GlifoSobre(color = if (estado.errorCorreo != null) RojoError else TextoSecundario)
            },
            placeholder = { Text("nombre@ejemplo.com", color = TextoSugerencia, fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = GrisCampo,
                focusedBorderColor = AzulPrimario,
                unfocusedBorderColor = GrisBorde,
                errorBorderColor = RojoError,
                focusedTextColor = TextoPrincipal,
                unfocusedTextColor = TextoPrincipal,
                cursorColor = AzulPrimario
            )
        )
        if (estado.errorCorreo != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = estado.errorCorreo, color = RojoError, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Contraseña",
            color = TextoPrincipal,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = estado.clave,
            onValueChange = onClaveChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !estado.procesando,
            singleLine = true,
            isError = estado.errorClave != null,
            visualTransformation = if (estado.claveVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            leadingIcon = {
                GlifoCandado(color = if (estado.errorClave != null) RojoError else TextoSecundario)
            },
            trailingIcon = {
                IconButton(onClick = onAlternarClaveVisible) {
                    GlifoVisibilidad(abierto = estado.claveVisible, color = TextoSecundario)
                }
            },
            placeholder = { Text("Introduce tu contraseña", color = TextoSugerencia, fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = GrisCampo,
                focusedBorderColor = AzulPrimario,
                unfocusedBorderColor = GrisBorde,
                errorBorderColor = RojoError,
                focusedTextColor = TextoPrincipal,
                unfocusedTextColor = TextoPrincipal,
                cursorColor = AzulPrimario
            )
        )
        if (estado.errorClave != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = estado.errorClave, color = RojoError, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = onAccederClick,
            enabled = !estado.procesando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulPrimario,
                contentColor = Color.White,
                disabledContainerColor = AzulPrimario.copy(alpha = 0.55f)
            )
        ) {
            if (estado.procesando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Iniciar sesión",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = GrisBorde)
            Text(
                text = "o",
                color = TextoSugerencia,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = GrisBorde)
        }

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedButton(
            onClick = onIrARegistro,
            enabled = !estado.procesando,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GrisBorde),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = TextoPrincipal
            )
        ) {
            Text(
                text = "Crear una cuenta nueva",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !estado.procesando, onClick = onIrARegistro),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "¿Primera vez en Nexo? ",
                color = TextoSecundario,
                fontSize = 12.sp
            )
            Text(
                text = "Regístrate",
                color = AzulPrimario,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MarcaNexo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(AzulPrimario),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val radio = w * 0.14f
                val grosor = 2.dp.toPx()
                drawCircle(Color.White, radius = radio, center = Offset(w * 0.25f, h * 0.28f))
                drawCircle(Color.White, radius = radio, center = Offset(w * 0.75f, h * 0.28f))
                drawCircle(Color.White, radius = radio, center = Offset(w * 0.25f, h * 0.74f))
                drawCircle(Color.White, radius = radio, center = Offset(w * 0.75f, h * 0.74f))
                drawLine(Color.White, Offset(w * 0.25f, h * 0.28f), Offset(w * 0.75f, h * 0.74f), grosor, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.75f, h * 0.28f), Offset(w * 0.25f, h * 0.74f), grosor, StrokeCap.Round)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Nexo",
            color = TextoPrincipal,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GlifoSobre(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val trazo = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = trazo
        )
        val pliegue = Path().apply {
            moveTo(w * 0.15f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.85f, h * 0.28f)
        }
        drawPath(pliegue, color, style = trazo)
    }
}

@Composable
private fun GlifoCandado(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val trazo = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.46f),
            size = Size(w * 0.64f, h * 0.42f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = trazo
        )
        val anilla = Path().apply {
            moveTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.32f, h * 0.32f)
            cubicTo(w * 0.32f, h * 0.14f, w * 0.68f, h * 0.14f, w * 0.68f, h * 0.32f)
            lineTo(w * 0.68f, h * 0.46f)
        }
        drawPath(anilla, color, style = trazo)
    }
}

@Composable
private fun GlifoVisibilidad(abierto: Boolean, color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val trazo = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val contorno = Path().apply {
            moveTo(w * 0.10f, h * 0.50f)
            cubicTo(w * 0.28f, h * 0.22f, w * 0.72f, h * 0.22f, w * 0.90f, h * 0.50f)
            cubicTo(w * 0.72f, h * 0.78f, w * 0.28f, h * 0.78f, w * 0.10f, h * 0.50f)
        }
        drawPath(contorno, color, style = trazo)
        drawCircle(color, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.50f), style = trazo)
        if (!abierto) {
            drawLine(color, Offset(w * 0.18f, h * 0.82f), Offset(w * 0.82f, h * 0.18f), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
private fun GlifoAlerta(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val grosor = 1.6.dp.toPx()
        drawCircle(color, radius = w * 0.42f, style = Stroke(grosor))
        drawLine(color, Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.54f), grosor, StrokeCap.Round)
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.70f))
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Acceso - Normal")
@Composable
private fun LoginNormalPreview() {
    LoginContent(
        estado = LoginUiState(correo = "pedro@example.com"),
        onCorreoChange = {},
        onClaveChange = {},
        onAlternarClaveVisible = {},
        onAccederClick = {},
        onIrARegistro = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "Acceso - Error")
@Composable
private fun LoginErrorPreview() {
    LoginContent(
        estado = LoginUiState(
            correo = "pedro@example.com",
            clave = "incorrecta",
            errorClave = "La contraseña introducida no es correcta."
        ),
        onCorreoChange = {},
        onClaveChange = {},
        onAlternarClaveVisible = {},
        onAccederClick = {},
        onIrARegistro = {}
    )
}