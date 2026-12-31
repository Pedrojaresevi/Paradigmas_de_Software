package com.example.paradigmasdesoftware.ui.login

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.modelo.Usuario

private val WayCostTeal = Color(0xFF1E5F5C)
private val WayCostTextPrimary = Color(0xFF2D3748)
private val WayCostTextSecondary = Color(0xFF6B7280)
private val WayCostPlaceholder = Color(0xFF9CA3AF)
private val WayCostFieldBg = Color(0xFFF4F6F8)
private val WayCostFieldBorder = Color(0xFFD5DCE0)
private val WayCostDivider = Color(0xFFE5E7EB)
private val WayCostError = Color(0xFFC62828)

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginExitoso: (Usuario) -> Unit = {},
    onIrARegistro: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.usuarioAutenticado) {
        uiState.usuarioAutenticado?.let { usuario ->
            onLoginExitoso(usuario)
        }
    }

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onContraseñaChange = viewModel::onContraseñaChange,
        onIniciarSesionClick = viewModel::iniciarSesion,
        onIrARegistro = onIrARegistro
    )
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onIniciarSesionClick: () -> Unit,
    onIrARegistro: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        WayCostLogo()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "WayCost",
            color = WayCostTeal,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Planifica tus rutas y calcula tus costes",
            color = WayCostTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(36.dp))

        CampoLogin(
            etiqueta = "Correo electrónico",
            valor = uiState.email,
            onValorChange = onEmailChange,
            placeholder = "correo@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando
        )

        Spacer(modifier = Modifier.height(18.dp))

        CampoLogin(
            etiqueta = "Contraseña",
            valor = uiState.contraseña,
            onValorChange = onContraseñaChange,
            placeholder = "••••••••",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            esPassword = true,
            enabled = !uiState.cargando
        )

        if (uiState.mensajeError != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = uiState.mensajeError,
                color = WayCostError,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (uiState.usuarioAutenticado != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "¡Sesión iniciada! Bienvenido, ${uiState.usuarioAutenticado.email}",
                color = WayCostTeal,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onIniciarSesionClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WayCostTeal,
                contentColor = Color.White,
                disabledContainerColor = WayCostTeal.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            )
        ) {
            if (uiState.cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Iniciar sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = WayCostDivider
            )
            Text(
                text = "o",
                color = WayCostPlaceholder,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = WayCostDivider
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿No tienes cuenta? ",
                color = WayCostTextSecondary,
                fontSize = 14.sp
            )
            Text(
                text = "Regístrate",
                color = WayCostTeal,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onIrARegistro)
            )
        }
    }
}

@Composable
private fun WayCostLogo() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(color = WayCostTeal, shape = RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(
                width = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            // Contorno del pin de ubicación
            val pinPath = Path().apply {
                moveTo(w * 0.50f, h * 0.92f)
                cubicTo(w * 0.50f, h * 0.92f, w * 0.85f, h * 0.62f, w * 0.85f, h * 0.40f)
                cubicTo(w * 0.85f, h * 0.19f, w * 0.69f, h * 0.08f, w * 0.50f, h * 0.08f)
                cubicTo(w * 0.31f, h * 0.08f, w * 0.15f, h * 0.19f, w * 0.15f, h * 0.40f)
                cubicTo(w * 0.15f, h * 0.62f, w * 0.50f, h * 0.92f, w * 0.50f, h * 0.92f)
                close()
            }
            drawPath(path = pinPath, color = Color.White, style = stroke)

            // Círculo interior del pin
            drawCircle(
                color = Color.White,
                radius = w * 0.14f,
                center = Offset(w * 0.50f, h * 0.40f),
                style = stroke
            )
        }
    }
}

@Composable
private fun CampoLogin(
    etiqueta: String,
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    esPassword: Boolean = false,
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            color = WayCostTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = WayCostPlaceholder,
                    fontSize = 14.sp
                )
            },
            visualTransformation = if (esPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = WayCostFieldBg,
                unfocusedContainerColor = WayCostFieldBg,
                disabledContainerColor = WayCostFieldBg,
                focusedBorderColor = WayCostTeal,
                unfocusedBorderColor = WayCostFieldBorder,
                focusedTextColor = WayCostTextPrimary,
                unfocusedTextColor = WayCostTextPrimary,
                cursorColor = WayCostTeal
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginScreenPreview() {
    LoginContent(
        uiState = LoginUiState(),
        onEmailChange = {},
        onContraseñaChange = {},
        onIniciarSesionClick = {},
        onIrARegistro = {}
    )
}