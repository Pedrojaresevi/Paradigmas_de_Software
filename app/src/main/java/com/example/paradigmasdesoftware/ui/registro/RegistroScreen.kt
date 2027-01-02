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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta Nexo (consistente con HU04)
private val NexoBlue = Color(0xFF2F63E8)
private val NexoBlueSoft = Color(0xFFEDF2FE)
private val NexoSurfaceTint = Color(0xFFF3F6FB)
private val NexoBorder = Color(0xFFE5EAF2)
private val NexoTextPrimary = Color(0xFF162033)
private val NexoTextSecondary = Color(0xFF64748B)
private val NexoHint = Color(0xFF94A3B8)
private val NexoDanger = Color(0xFFD9383A)
private val NexoDangerSoft = Color(0xFFFEEFEF)
private val NexoDangerBorder = Color(0xFFF6C6C6)
private val NexoWarning = Color(0xFFF59E0B)
private val NexoSuccess = Color(0xFF149E5A)
private val NexoSuccessSoft = Color(0xFFE7F7EE)

@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onIrAIniciarSesion: () -> Unit = {},
    onContinuarTrasRegistro: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.paso) {
        PasoRegistro.FORMULARIO -> FormularioRegistroContent(
            uiState = uiState,
            onEmailChange = viewModel::onEmailChange,
            onContrasenaChange = viewModel::onContrasenaChange,
            onConfirmarContrasenaChange = viewModel::onConfirmarContrasenaChange,
            onToggleMostrarContrasena = viewModel::toggleMostrarContrasena,
            onToggleMostrarConfirmarContrasena = viewModel::toggleMostrarConfirmarContrasena,
            onRegistrarClick = viewModel::registrar,
            onIrAIniciarSesion = onIrAIniciarSesion
        )

        PasoRegistro.CUENTA_CREADA -> CuentaCreadaContent(
            email = uiState.emailRegistrado,
            onEntrarApp = onContinuarTrasRegistro,
            onIrAIniciarSesion = onIrAIniciarSesion
        )
    }
}

// ---------- Pantalla 1: Formulario Crear cuenta ----------

@Composable
private fun FormularioRegistroContent(
    uiState: RegistroUiState,
    onEmailChange: (String) -> Unit,
    onContrasenaChange: (String) -> Unit,
    onConfirmarContrasenaChange: (String) -> Unit,
    onToggleMostrarContrasena: () -> Unit,
    onToggleMostrarConfirmarContrasena: () -> Unit,
    onRegistrarClick: () -> Unit,
    onIrAIniciarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        // Cabecera marca + etiqueta
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexoCabeceraMarca()
            Surface(shape = RoundedCornerShape(50), color = NexoBlueSoft) {
                Text(
                    text = "Registro",
                    color = NexoBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Crear cuenta",
            color = NexoTextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Regístrate en Nexo para guardar tus rutas, lugares favoritos y vehículos.",
            color = NexoTextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Banner de error general (ej. sin conexión)
        if (uiState.mensajeErrorGeneral != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NexoDangerSoft,
                border = BorderStroke(1.dp, NexoDangerBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoAlertaCircular(color = NexoDanger, sizeDp = 18)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = uiState.mensajeErrorGeneral,
                        color = NexoDanger,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Campo: Correo electrónico
        EtiquetaCampo("Correo electrónico")
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.cargando,
            singleLine = true,
            isError = uiState.errorEmail != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            leadingIcon = { IconoCorreo(color = if (uiState.errorEmail != null) NexoDanger else NexoTextSecondary) },
            placeholder = { Text("nombre@ejemplo.com", color = NexoHint, fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = coloresCampoNexo()
        )
        if (uiState.errorEmail != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.errorEmail,
                color = NexoDanger,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Campo: Contraseña
        EtiquetaCampo("Contraseña")
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.contrasena,
            onValueChange = onContrasenaChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.cargando,
            singleLine = true,
            isError = uiState.errorContrasena != null,
            visualTransformation = if (uiState.mostrarContrasena) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            leadingIcon = { IconoCandado(color = if (uiState.errorContrasena != null) NexoDanger else NexoTextSecondary) },
            trailingIcon = {
                IconButton(onClick = onToggleMostrarContrasena) {
                    IconoOjo(visible = uiState.mostrarContrasena, color = NexoTextSecondary)
                }
            },
            placeholder = { Text("Mínimo 6 caracteres", color = NexoHint, fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = coloresCampoNexo()
        )

        Spacer(modifier = Modifier.height(8.dp))
        IndicadorSeguridadContrasena(nivel = uiState.nivelSeguridadContrasena)

        if (uiState.errorContrasena != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.errorContrasena,
                color = NexoDanger,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Campo: Confirmar contraseña
        EtiquetaCampo("Confirmar contraseña")
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.confirmarContrasena,
            onValueChange = onConfirmarContrasenaChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.cargando,
            singleLine = true,
            isError = uiState.errorConfirmarContrasena != null,
            visualTransformation = if (uiState.mostrarConfirmarContrasena) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            leadingIcon = { IconoCandado(color = if (uiState.errorConfirmarContrasena != null) NexoDanger else NexoTextSecondary) },
            trailingIcon = {
                IconButton(onClick = onToggleMostrarConfirmarContrasena) {
                    IconoOjo(visible = uiState.mostrarConfirmarContrasena, color = NexoTextSecondary)
                }
            },
            placeholder = { Text("Repite tu contraseña", color = NexoHint, fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = coloresCampoNexo()
        )
        if (uiState.errorConfirmarContrasena != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.errorConfirmarContrasena,
                color = NexoDanger,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Botón principal
        Button(
            onClick = onRegistrarClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoBlue,
                contentColor = Color.White,
                disabledContainerColor = NexoBlue.copy(alpha = 0.55f)
            )
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Crear cuenta",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconoFlechaDerecha(color = Color.White, sizeDp = 16)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Enlace a iniciar sesión
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿Ya tienes una cuenta? ",
                color = NexoTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "Inicia sesión",
                color = NexoBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(enabled = !uiState.cargando, onClick = onIrAIniciarSesion)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PieSeguridad(texto = "Tus datos se guardan de forma segura en Nexo")
    }
}

// ---------- Pantalla 2: Cuenta creada con éxito ----------

@Composable
private fun CuentaCreadaContent(
    email: String,
    onEntrarApp: () -> Unit,
    onIrAIniciarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexoCabeceraMarca()
            Surface(shape = RoundedCornerShape(50), color = NexoSuccessSoft) {
                Text(
                    text = "Cuenta lista",
                    color = NexoSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = NexoSuccessSoft, radius = size.minDimension * 0.44f)
                drawCircle(
                    color = NexoBlue,
                    radius = 4.dp.toPx(),
                    center = Offset(size.width * 0.14f, size.height * 0.24f)
                )
                drawCircle(
                    color = NexoWarning,
                    radius = 3.5.dp.toPx(),
                    center = Offset(size.width * 0.87f, size.height * 0.21f)
                )
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(NexoSuccess),
                contentAlignment = Alignment.Center
            ) {
                IconoCheck(color = Color.White, sizeDp = 30)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¡Cuenta creada!",
            color = NexoTextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Ya puedes empezar a organizar tus viajes, lugares y vehículos en Nexo.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NexoSurfaceTint
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = NexoBlueSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoCorreo(color = NexoBlue)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Correo registrado",
                        color = NexoTextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = email,
                        color = NexoTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = NexoSuccessSoft) {
                    Text(
                        text = "Activo",
                        color = NexoSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onEntrarApp,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Entrar en Nexo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoFlechaDerecha(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onIrAIniciarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NexoBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = NexoTextPrimary
            )
        ) {
            Text(
                text = "Ir a iniciar sesión",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        PieSeguridad(texto = "Sesión iniciada de forma segura")
    }
}

// ---------- Componentes reutilizables ----------

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        color = NexoTextPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun coloresCampoNexo() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = NexoSurfaceTint.copy(alpha = 0.45f),
    focusedBorderColor = NexoBlue,
    unfocusedBorderColor = NexoBorder,
    errorBorderColor = NexoDanger,
    focusedTextColor = NexoTextPrimary,
    unfocusedTextColor = NexoTextPrimary,
    cursorColor = NexoBlue
)

@Composable
private fun IndicadorSeguridadContrasena(nivel: Int) {
    val colorActivo = when (nivel) {
        1 -> NexoDanger
        2 -> NexoWarning
        3 -> NexoSuccess
        else -> NexoBorder
    }
    val texto = when (nivel) {
        0 -> "Usa al menos 6 caracteres"
        1 -> "Seguridad baja"
        2 -> "Seguridad media"
        else -> "Contraseña segura"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < nivel) colorActivo else NexoBorder)
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = texto,
            color = if (nivel == 0) NexoTextSecondary else colorActivo,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun NexoCabeceraMarca() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(NexoBlue),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width; val h = size.height
                drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.25f, h * 0.28f))
                drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.75f, h * 0.28f))
                drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.25f, h * 0.74f))
                drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.75f, h * 0.74f))
                drawLine(Color.White, Offset(w * 0.25f, h * 0.28f), Offset(w * 0.75f, h * 0.74f), 2.dp.toPx(), StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.75f, h * 0.28f), Offset(w * 0.25f, h * 0.74f), 2.dp.toPx(), StrokeCap.Round)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Nexo",
            color = NexoTextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PieSeguridad(texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCandadoPequeno(color = NexoHint)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = texto, color = NexoTextSecondary, fontSize = 11.sp)
    }
}

// ---------- Iconos vectoriales en Canvas ----------

@Composable
private fun IconoCorreo(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = st
        )
        val solapa = Path().apply {
            moveTo(w * 0.15f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.85f, h * 0.28f)
        }
        drawPath(solapa, color, style = st)
    }
}

@Composable
private fun IconoCandado(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.46f),
            size = Size(w * 0.64f, h * 0.42f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = st
        )
        val arco = Path().apply {
            moveTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.32f, h * 0.32f)
            cubicTo(w * 0.32f, h * 0.14f, w * 0.68f, h * 0.14f, w * 0.68f, h * 0.32f)
            lineTo(w * 0.68f, h * 0.46f)
        }
        drawPath(arco, color, style = st)
    }
}

@Composable
private fun IconoCandadoPequeno(color: Color) {
    IconoCandado(color = color, sizeDp = 13)
}

@Composable
private fun IconoOjo(visible: Boolean, color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val contorno = Path().apply {
            moveTo(w * 0.10f, h * 0.50f)
            cubicTo(w * 0.28f, h * 0.22f, w * 0.72f, h * 0.22f, w * 0.90f, h * 0.50f)
            cubicTo(w * 0.72f, h * 0.78f, w * 0.28f, h * 0.78f, w * 0.10f, h * 0.50f)
        }
        drawPath(contorno, color, style = st)
        drawCircle(color, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.50f), style = st)
        if (!visible) {
            drawLine(color, Offset(w * 0.18f, h * 0.82f), Offset(w * 0.82f, h * 0.18f), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
private fun IconoAlertaCircular(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.6.dp.toPx()
        drawCircle(color, radius = w * 0.42f, style = Stroke(s))
        drawLine(color, Offset(w * 0.50f, h * 0.28f), Offset(w * 0.50f, h * 0.54f), s, StrokeCap.Round)
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.70f))
    }
}

@Composable
private fun IconoFlechaDerecha(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.8.dp.toPx()
        drawLine(color, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), s, StrokeCap.Round)
        val p = Path().apply {
            moveTo(w * 0.56f, h * 0.24f); lineTo(w * 0.84f, h * 0.50f); lineTo(w * 0.56f, h * 0.76f)
        }
        drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCheck(color: Color, sizeDp: Int = 24) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.52f); lineTo(w * 0.42f, h * 0.74f); lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(p, color, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

// ---------- Previews ----------

@Preview(showBackground = true, showSystemUi = true, name = "1. Crear cuenta")
@Composable
private fun FormularioRegistroPreview() {
    FormularioRegistroContent(
        uiState = RegistroUiState(email = "ana@ejemplo.com"),
        onEmailChange = {}, onContrasenaChange = {}, onConfirmarContrasenaChange = {},
        onToggleMostrarContrasena = {}, onToggleMostrarConfirmarContrasena = {},
        onRegistrarClick = {}, onIrAIniciarSesion = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Errores de validación")
@Composable
private fun FormularioRegistroErrorPreview() {
    FormularioRegistroContent(
        uiState = RegistroUiState(
            email = "correo-invalido",
            contrasena = "123",
            errorEmail = "Introduce un correo electrónico válido.",
            errorContrasena = "La contraseña debe tener al menos 6 caracteres."
        ),
        onEmailChange = {}, onContrasenaChange = {}, onConfirmarContrasenaChange = {},
        onToggleMostrarContrasena = {}, onToggleMostrarConfirmarContrasena = {},
        onRegistrarClick = {}, onIrAIniciarSesion = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Cuenta creada")
@Composable
private fun CuentaCreadaPreview() {
    CuentaCreadaContent(
        email = "ana@ejemplo.com",
        onEntrarApp = {},
        onIrAIniciarSesion = {}
    )
}