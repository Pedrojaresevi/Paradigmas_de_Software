package com.example.paradigmasdesoftware.ui.registro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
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

private val WayCostTeal = Color(0xFF1D5E5A)
private val WayCostLabel = Color(0xFF374151)
private val WayCostTextPrimary = Color(0xFF1F2937)
private val WayCostTextSecondary = Color(0xFF6B7280)
private val WayCostPlaceholder = Color(0xFF9CA3AF)
private val WayCostFieldBg = Color(0xFFF7F9FA)
private val WayCostFieldBorder = Color(0xFFDCE3E8)
private val WayCostDivider = Color(0xFFE5E7EB)
private val WayCostError = Color(0xFFC62828)

@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onRegistroExitoso: (Usuario) -> Unit = {},
    onIrAIniciarSesion: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.usuarioRegistrado) {
        uiState.usuarioRegistrado?.let { usuario ->
            onRegistroExitoso(usuario)
        }
    }

    RegistroContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onContraseñaChange = viewModel::onContraseñaChange,
        onConfirmarContraseñaChange = viewModel::onConfirmarContraseñaChange,
        onRegistrarClick = viewModel::registrar,
        onIrAIniciarSesion = onIrAIniciarSesion
    )
}

@Composable
private fun RegistroContent(
    uiState: RegistroUiState,
    onEmailChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onConfirmarContraseñaChange: (String) -> Unit,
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
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(68.dp))

        Text(
            text = "Crear cuenta",
            color = WayCostTeal,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Regístrate en WayCost",
            color = WayCostTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(36.dp))

        CampoFormulario(
            etiqueta = "Correo electrónico",
            valor = uiState.email,
            onValorChange = onEmailChange,
            placeholder = "correo@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoFormulario(
            etiqueta = "Contraseña",
            valor = uiState.contraseña,
            onValorChange = onContraseñaChange,
            placeholder = "Mínimo 8 caracteres",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            esPassword = true,
            enabled = !uiState.cargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoFormulario(
            etiqueta = "Confirmar contraseña",
            valor = uiState.confirmarContraseña,
            onValorChange = onConfirmarContraseñaChange,
            placeholder = "Repite tu contraseña",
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

        if (uiState.usuarioRegistrado != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "¡Registro completado! Bienvenido, ${uiState.usuarioRegistrado.email}",
                color = WayCostTeal,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRegistrarClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 0.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = WayCostTeal,
                contentColor = Color.White,
                disabledContainerColor = WayCostTeal.copy(alpha = 0.6f),
                disabledContentColor = Color.White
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
                    text = "Registrarse",
                    fontSize = 15.sp,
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
                text = "¿Ya tienes cuenta? ",
                color = WayCostTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "Iniciar sesión",
                color = WayCostTeal,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onIrAIniciarSesion)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun CampoFormulario(
    etiqueta: String,
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    esPassword: Boolean = false,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val estaEnfocado by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(10.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            color = WayCostLabel,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = valor,
            onValueChange = onValorChange,
            enabled = enabled,
            singleLine = true,
            interactionSource = interactionSource,
            textStyle = TextStyle(
                color = WayCostTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            ),
            cursorBrush = SolidColor(WayCostTeal),
            visualTransformation = if (esPassword) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(shape)
                        .background(WayCostFieldBg)
                        .border(
                            width = if (estaEnfocado) 1.5.dp else 1.dp,
                            color = if (estaEnfocado) WayCostTeal else WayCostFieldBorder,
                            shape = shape
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (valor.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = WayCostPlaceholder,
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegistroScreenPreview() {
    RegistroContent(
        uiState = RegistroUiState(),
        onEmailChange = {},
        onContraseñaChange = {},
        onConfirmarContraseñaChange = {},
        onRegistrarClick = {},
        onIrAIniciarSesion = {}
    )
}