package com.example.paradigmasdesoftware.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.modelo.Usuario

// Paleta Nexo (Figma HU-02)
private val NexoBlue = Color(0xFF2F63E8)
private val NexoBlueSoft = Color(0xFFEDF2FE)
private val NexoNavy = Color(0xFF132544)
private val NexoNavyCard = Color(0xFF223656)
private val NexoNavyHighlightBorder = Color(0xFF4A7CFF)
private val NexoNavyMuted = Color(0xFF9EB0CC)
private val NexoSurfaceTint = Color(0xFFF3F6FB)
private val NexoBorder = Color(0xFFE2E8F0)
private val NexoTextPrimary = Color(0xFF162033)
private val NexoTextSecondary = Color(0xFF64748B)
private val NexoHint = Color(0xFF94A3B8)
private val NexoSuccess = Color(0xFF149E5A)
private val NexoSuccessSoft = Color(0xFFE7F7EE)
private val NexoDanger = Color(0xFFD9383A)
private val NexoDangerSoft = Color(0xFFFEEFEF)
private val NexoDangerFieldBg = Color(0xFFFFF5F5)
private val NexoDangerBorder = Color(0xFFF5B7B7)

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginExitoso: (Usuario) -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onAbrirCorreo: () -> Unit = {},
    onIrAPerfil: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.paso) {
        if (uiState.paso == PasoLogin.INICIO_NEXO) {
            uiState.usuarioAutenticado?.let(onLoginExitoso)
        }
    }

    when (uiState.paso) {
        PasoLogin.INICIAR_SESION -> IniciarSesionContent(
            uiState = uiState,
            onEmailChange = viewModel::onEmailChange,
            onContraseñaChange = viewModel::onContraseñaChange,
            onTogglePassword = viewModel::togglePasswordVisible,
            onRecordarChange = viewModel::onRecordarSesionChange,
            onOlvidasteClick = viewModel::irARecuperarContrasena,
            onIniciarSesionClick = viewModel::iniciarSesion,
            onIrARegistro = onIrARegistro
        )

        PasoLogin.CREDENCIALES_INCORRECTAS -> CredencialesIncorrectasContent(
            uiState = uiState,
            onEmailChange = viewModel::onEmailChange,
            onContraseñaChange = viewModel::onContraseñaChange,
            onTogglePassword = viewModel::togglePasswordVisible,
            onRecordarChange = viewModel::onRecordarSesionChange,
            onRecuperarClick = viewModel::irARecuperarContrasena,
            onReintentarClick = viewModel::iniciarSesion,
            onIrARegistro = onIrARegistro
        )

        PasoLogin.RECUPERAR_CONTRASENA -> RecuperarContrasenaContent(
            uiState = uiState,
            onVolver = viewModel::volverAIniciarSesion,
            onEmailChange = viewModel::onEmailRecuperacionChange,
            onEnviarClick = viewModel::enviarInstrucciones
        )

        PasoLogin.INSTRUCCIONES_ENVIADAS -> InstruccionesEnviadasContent(
            uiState = uiState,
            onAbrirCorreo = onAbrirCorreo,
            onVolverALogin = viewModel::volverAIniciarSesion,
            onReenviar = viewModel::enviarInstrucciones
        )

        PasoLogin.INICIO_NEXO -> InicioNexoContent(
            uiState = uiState,
            onIrAPerfil = onIrAPerfil
        )
    }
}

// ---------- Pantalla 1: Iniciar sesión ----------

@Composable
private fun IniciarSesionContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onRecordarChange: (Boolean) -> Unit,
    onOlvidasteClick: () -> Unit,
    onIniciarSesionClick: () -> Unit,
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
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        NexoCabeceraMarca()

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Qué bueno verte de nuevo",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Inicia sesión para volver a tu espacio de Nexo.",
            color = NexoTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        CampoLogin(
            etiqueta = "Correo electrónico",
            valor = uiState.email,
            onValorChange = onEmailChange,
            placeholder = "ana@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando,
            esError = false,
            iconoInicio = { color -> IconoCorreo(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoLogin(
            etiqueta = "Contraseña",
            valor = uiState.contraseña,
            onValorChange = onContraseñaChange,
            placeholder = "••••••••••",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            esPassword = true,
            passwordVisible = uiState.passwordVisible,
            onTogglePassword = onTogglePassword,
            enabled = !uiState.cargando,
            esError = false,
            iconoInicio = { color -> IconoCandado(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { onRecordarChange(!uiState.recordarSesion) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexoCheckbox(checked = uiState.recordarSesion)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recordar sesión",
                    color = NexoTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "¿Olvidaste tu contraseña?",
                color = NexoBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onOlvidasteClick)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoBlueSoft
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoEscudoCheck(color = NexoBlue, sizeDp = 18)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Tu espacio te está esperando",
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tus proyectos y preferencias siguen tal como los dejaste.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(86.dp))

        Button(
            onClick = onIniciarSesionClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoBlue,
                contentColor = Color.White,
                disabledContainerColor = NexoBlue.copy(alpha = 0.6f)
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
                    text = "Iniciar sesión",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconoFlechaDerecha(color = Color.White, sizeDp = 16)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿Aún no tienes una cuenta? ",
                color = NexoTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "Crear cuenta",
                color = NexoBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onIrARegistro)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PieSeguridad(texto = "Sesión protegida y datos cifrados")
    }
}

// ---------- Pantalla 2: Credenciales incorrectas ----------

@Composable
private fun CredencialesIncorrectasContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onRecordarChange: (Boolean) -> Unit,
    onRecuperarClick: () -> Unit,
    onReintentarClick: () -> Unit,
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
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        NexoCabeceraMarca()

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "No pudimos iniciar sesión",
            color = NexoTextPrimary,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Comprueba tus datos e inténtalo de nuevo.",
            color = NexoTextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Banner rojo superior
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoDangerSoft,
            border = BorderStroke(1.dp, NexoDangerBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                IconoErrorCirculo(color = NexoDanger, sizeDp = 18)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = uiState.mensajeError ?: "Correo o contraseña incorrectos",
                        color = NexoDanger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Revisa que no haya espacios ni errores al escribir.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CampoLogin(
            etiqueta = "Correo electrónico",
            valor = uiState.email,
            onValorChange = onEmailChange,
            placeholder = "ana@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando,
            esError = true,
            iconoInicio = { color -> IconoCorreo(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoErrorCirculo(color = NexoDanger, sizeDp = 13)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = uiState.errorEmail ?: "Comprueba que este correo sea el de tu cuenta.",
                color = NexoDanger,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        CampoLogin(
            etiqueta = "Contraseña",
            valor = uiState.contraseña,
            onValorChange = onContraseñaChange,
            placeholder = "••••••••••",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            esPassword = true,
            passwordVisible = uiState.passwordVisible,
            onTogglePassword = onTogglePassword,
            enabled = !uiState.cargando,
            esError = true,
            iconoInicio = { color -> IconoCandado(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoErrorCirculo(color = NexoDanger, sizeDp = 13)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = uiState.errorPassword ?: "La contraseña no coincide con este correo.",
                color = NexoDanger,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { onRecordarChange(!uiState.recordarSesion) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexoCheckbox(checked = uiState.recordarSesion)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recordar sesión",
                    color = NexoTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "Recuperar contraseña",
                color = NexoBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onRecuperarClick)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = NexoSurfaceTint
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoInfoCirculo(color = NexoTextSecondary, sizeDp = 16)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Si cambiaste tu contraseña recientemente, utiliza la más nueva.",
                    color = NexoTextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onReintentarClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoBlue,
                contentColor = Color.White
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
                    text = "Intentar de nuevo",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconoRefrescar(color = Color.White, sizeDp = 16)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿No tienes cuenta? ",
                color = NexoTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "Crear cuenta",
                color = NexoBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onIrARegistro)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PieSeguridad(texto = "Nunca compartiremos tus datos de acceso")
    }
}

// ---------- Pantalla 3: Recuperar contraseña ----------

@Composable
private fun RecuperarContrasenaContent(
    uiState: LoginUiState,
    onVolver: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEnviarClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .clickable(onClick = onVolver),
                shape = RoundedCornerShape(12.dp),
                color = NexoSurfaceTint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    IconoFlechaAtras(color = NexoTextPrimary, sizeDp = 18)
                }
            }
            Text(
                text = "Recuperar acceso",
                color = NexoTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = NexoBlueSoft
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconoLlave(color = NexoBlue, sizeDp = 22)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Recupera tu acceso",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Escribe el correo de tu cuenta y te enviaremos instrucciones para crear una nueva contraseña.",
            color = NexoTextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        CampoLogin(
            etiqueta = "Correo electrónico",
            valor = uiState.emailRecuperacion,
            onValorChange = onEmailChange,
            placeholder = "ana@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            enabled = !uiState.cargando,
            esError = uiState.errorRecuperacion != null,
            iconoInicio = { color -> IconoCorreo(color = color, sizeDp = 18) }
        )

        if (uiState.errorRecuperacion != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoErrorCirculo(color = NexoDanger, sizeDp = 13)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = uiState.errorRecuperacion, color = NexoDanger, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoBlueSoft
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                IconoInfoCirculo(color = NexoBlue, sizeDp = 18)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Usa el correo con el que te registraste",
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Por seguridad, el enlace caducará 30 minutos después del envío.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoSurfaceTint
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "¿Qué ocurrirá después?",
                    color = NexoTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                FilaPasoNumerado("1", "Recibirás un correo con un enlace seguro.")
                Spacer(modifier = Modifier.height(8.dp))
                FilaPasoNumerado("2", "Podrás elegir una contraseña nueva.")
            }
        }

        Spacer(modifier = Modifier.height(54.dp))

        Button(
            onClick = onEnviarClick,
            enabled = !uiState.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoBlue,
                contentColor = Color.White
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
                    text = "Enviar instrucciones",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconoAvionPapel(color = Color.White, sizeDp = 16)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Volver a iniciar sesión",
            color = NexoBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onVolver)
                .padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PieSeguridad(texto = "Solo tú podrás restablecer la contraseña")
    }
}

@Composable
private fun FilaPasoNumerado(numero: String, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(NexoBlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numero,
                color = NexoBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = texto,
            color = NexoTextSecondary,
            fontSize = 12.sp
        )
    }
}

// ---------- Pantalla 4: Instrucciones enviadas ----------

@Composable
private fun InstruccionesEnviadasContent(
    uiState: LoginUiState,
    onAbrirCorreo: () -> Unit,
    onVolverALogin: () -> Unit,
    onReenviar: () -> Unit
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
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoCheck(color = NexoSuccess, sizeDp = 11)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Correo enviado",
                        color = NexoSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = NexoSuccessSoft, radius = size.minDimension * 0.44f)
                drawCircle(color = Color(0xFFF59E0B), radius = 4.dp.toPx(), center = Offset(size.width * 0.14f, size.height * 0.25f))
                drawCircle(color = Color(0xFF7C3AED), radius = 3.5.dp.toPx(), center = Offset(size.width * 0.87f, size.height * 0.22f))
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(NexoSuccess),
                contentAlignment = Alignment.Center
            ) {
                IconoCorreo(color = Color.White, sizeDp = 28)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Revisa tu correo",
            color = NexoTextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Enviamos las instrucciones para\nrestablecer tu contraseña a\n${uiState.emailRecuperacionMostrar}.",
            color = NexoTextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, NexoBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = NexoBlueSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoCorreo(color = NexoBlue, sizeDp = 18)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.emailRecuperacionMostrar,
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "El enlace caduca en 30 minutos",
                        color = NexoTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = NexoSuccessSoft) {
                    Text(
                        text = "Enviado",
                        color = NexoSuccess,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoSurfaceTint
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                IconoInfoCirculo(color = NexoTextSecondary, sizeDp = 17)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "¿No lo encuentras?",
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Revisa spam o espera un minuto antes de reenviar.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onAbrirCorreo,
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
                text = "Abrir mi correo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoEnlaceExterno(color = Color.White, sizeDp = 15)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onVolverALogin,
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
            IconoFlechaAtras(color = NexoTextPrimary, sizeDp = 15)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Volver a iniciar sesión",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Reenviar instrucciones",
            color = NexoBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onReenviar)
                .padding(vertical = 2.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        PieSeguridad(texto = "El enlace solo funcionará una vez")
    }
}

// ---------- Pantalla 5: Inicio de Nexo ----------

@Composable
private fun InicioNexoContent(
    uiState: LoginUiState,
    onIrAPerfil: () -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { NexoInicioBottomBar(onIrAPerfil = onIrAPerfil) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Cabecera: logo + campana + avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NexoCabeceraMarca()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = NexoSurfaceTint
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconoCampana(color = NexoTextPrimary, sizeDp = 17)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(NexoNavy)
                            .clickable(onClick = onIrAPerfil),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.iniciales,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Banner verde "Sesión iniciada correctamente"
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = NexoSuccessSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(NexoSuccess),
                        contentAlignment = Alignment.Center
                    ) {
                        IconoCheck(color = Color.White, sizeDp = 11)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sesión iniciada correctamente",
                        color = NexoSuccess,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Buenos días, ${uiState.nombreCorto}",
                color = NexoTextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = "¿A dónde vas hoy?",
                color = NexoTextPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Tarjeta oscura "Planifica tu ruta"
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = NexoNavy
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Planifica tu ruta",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Compara y elige cómo moverte.",
                        color = NexoNavyMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CajaRutaDark(etiqueta = "Origen", valor = "Casa")
                    Spacer(modifier = Modifier.height(8.dp))
                    CajaRutaDark(etiqueta = "Destino", valor = "Oficina")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "TRANSPORTE · ESTIMACIONES",
                        color = NexoNavyMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TarjetaEstimacionDark("Metro", "~2,50 €", "~12 min", "~12 kcal", false, Modifier.weight(1f))
                        TarjetaEstimacionDark("Bici", "~0 €", "~18 min", "~180 kcal", false, Modifier.weight(1f))
                        TarjetaEstimacionDark("Bus · óptima", "~2 €", "~10 min", "~8 kcal", true, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NexoBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Calcular ruta",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconoFlechaDiagonal(color = Color.White, sizeDp = 14)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BotonSecundarioDark("Lugares", Modifier.weight(1f)) {
                            IconoPin(color = Color.White, sizeDp = 14)
                        }
                        BotonSecundarioDark("Vehículos", Modifier.weight(1f)) {
                            IconoCoche(color = Color.White, sizeDp = 15)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Sección "Rutas recientes"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rutas recientes",
                    color = NexoTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Ver todo",
                    color = NexoBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FilaRutaReciente("Casa → Oficina", "Metro · ~12 min · ~12 kcal")
            HorizontalDivider(thickness = 1.dp, color = NexoBorder)
            FilaRutaReciente("Oficina → Gimnasio", "Bici · ~18 min · ~180 kcal")
        }
    }
}

@Composable
private fun CajaRutaDark(etiqueta: String, valor: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(11.dp),
        color = NexoNavyCard
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = etiqueta, color = NexoNavyMuted, fontSize = 9.sp)
                Text(text = valor, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            IconoChevron(color = NexoNavyMuted, sizeDp = 14)
        }
    }
}

@Composable
private fun TarjetaEstimacionDark(
    modo: String,
    precio: String,
    duracion: String,
    calorias: String,
    destacada: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = NexoNavyCard,
        border = if (destacada) BorderStroke(1.2.dp, NexoNavyHighlightBorder) else null
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)) {
            Text(text = modo, color = NexoNavyMuted, fontSize = 9.sp, maxLines = 1)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = precio, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = duracion, color = NexoNavyMuted, fontSize = 9.sp)
            Text(text = calorias, color = NexoNavyMuted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun BotonSecundarioDark(
    texto: String,
    modifier: Modifier = Modifier,
    icono: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = NexoNavyCard
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            icono()
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = texto, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun FilaRutaReciente(titulo: String, detalle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = titulo, color = NexoTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = detalle, color = NexoTextSecondary, fontSize = 11.sp)
        }
        IconoChevron(color = NexoHint, sizeDp = 15)
    }
}

@Composable
private fun NexoInicioBottomBar(onIrAPerfil: () -> Unit) {
    Surface(color = Color.White) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = NexoBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemNavInicio("Inicio", true, Modifier.weight(1f), { IconoCasa(NexoBlue) }) {}
                ItemNavInicio("Rutas", false, Modifier.weight(1f), { IconoRuta(NexoTextSecondary) }) {}
                ItemNavInicio("Lugares", false, Modifier.weight(1f), { IconoPin(NexoTextSecondary, 19) }) {}
                ItemNavInicio("Perfil", false, Modifier.weight(1f), { IconoPersona(NexoTextSecondary) }, onIrAPerfil)
            }
        }
    }
}

@Composable
private fun ItemNavInicio(
    texto: String,
    activo: Boolean,
    modifier: Modifier = Modifier,
    icono: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icono()
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = texto,
            color = if (activo) NexoBlue else NexoTextSecondary,
            fontSize = 10.sp,
            fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// ---------- Componentes compartidos HU-02 ----------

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
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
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
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    enabled: Boolean = true,
    esError: Boolean = false,
    iconoInicio: @Composable (Color) -> Unit
) {
    val iconColor = if (esError) NexoDanger else NexoTextSecondary
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            color = NexoTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(7.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true,
            leadingIcon = { iconoInicio(iconColor) },
            trailingIcon = if (esPassword && onTogglePassword != null) {
                {
                    Box(
                        modifier = Modifier
                            .clickable(onClick = onTogglePassword)
                            .padding(8.dp)
                    ) {
                        IconoOjo(
                            visible = passwordVisible,
                            color = iconColor,
                            sizeDp = 18
                        )
                    }
                }
            } else {
                null
            },
            placeholder = { Text(text = placeholder, color = NexoHint, fontSize = 14.sp) },
            visualTransformation = if (esPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (esError) NexoDangerFieldBg else Color.White,
                unfocusedContainerColor = if (esError) NexoDangerFieldBg else Color.White,
                disabledContainerColor = NexoSurfaceTint,
                focusedBorderColor = if (esError) NexoDanger else NexoBlue,
                unfocusedBorderColor = if (esError) NexoDanger else NexoBorder,
                focusedTextColor = if (esError) NexoDanger else NexoTextPrimary,
                unfocusedTextColor = if (esError) NexoDanger else NexoTextPrimary,
                cursorColor = if (esError) NexoDanger else NexoBlue
            )
        )
    }
}

@Composable
private fun NexoCheckbox(checked: Boolean) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (checked) NexoBlue else Color.White)
            .border(
                width = 1.5.dp,
                color = if (checked) NexoBlue else NexoBorder,
                shape = RoundedCornerShape(5.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) IconoCheck(color = Color.White, sizeDp = 12)
    }
}

@Composable
private fun PieSeguridad(texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoCandado(color = NexoHint, sizeDp = 13)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = texto, color = NexoTextSecondary, fontSize = 11.sp)
    }
}

// ---------- Iconos vectoriales en Canvas ----------

@Composable
private fun IconoCorreo(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = st
        )
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.28f); lineTo(w * 0.50f, h * 0.54f); lineTo(w * 0.84f, h * 0.28f)
        }
        drawPath(p, color, style = st)
    }
}

@Composable
private fun IconoCandado(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.60f, h * 0.42f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = st
        )
        val arco = Path().apply {
            moveTo(w * 0.34f, h * 0.46f)
            lineTo(w * 0.34f, h * 0.32f)
            cubicTo(w * 0.34f, h * 0.12f, w * 0.66f, h * 0.12f, w * 0.66f, h * 0.32f)
            lineTo(w * 0.66f, h * 0.46f)
        }
        drawPath(arco, color, style = st)
    }
}

@Composable
private fun IconoOjo(visible: Boolean, color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.10f, h * 0.50f)
            cubicTo(w * 0.28f, h * 0.18f, w * 0.72f, h * 0.18f, w * 0.90f, h * 0.50f)
            cubicTo(w * 0.72f, h * 0.82f, w * 0.28f, h * 0.82f, w * 0.10f, h * 0.50f)
            close()
        }
        drawPath(p, color, style = st)
        drawCircle(color, radius = w * 0.12f, center = Offset(w * 0.50f, h * 0.50f), style = st)
        if (!visible) {
            drawLine(color, Offset(w * 0.18f, h * 0.82f), Offset(w * 0.82f, h * 0.18f), 1.6.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
private fun IconoEscudoCheck(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.26f)
            lineTo(w * 0.84f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.72f, w * 0.68f, h * 0.84f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.84f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.26f)
            close()
        }
        drawPath(p, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val c = Path().apply {
            moveTo(w * 0.35f, h * 0.50f); lineTo(w * 0.46f, h * 0.62f); lineTo(w * 0.67f, h * 0.39f)
        }
        drawPath(c, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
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
private fun IconoFlechaAtras(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.8.dp.toPx()
        drawLine(color, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), s, StrokeCap.Round)
        val p = Path().apply {
            moveTo(w * 0.46f, h * 0.24f); lineTo(w * 0.20f, h * 0.50f); lineTo(w * 0.46f, h * 0.76f)
        }
        drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoFlechaDiagonal(color: Color, sizeDp: Int = 14) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.8.dp.toPx()
        drawLine(color, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.78f, h * 0.22f), s, StrokeCap.Round)
        val p = Path().apply {
            moveTo(w * 0.42f, h * 0.22f); lineTo(w * 0.78f, h * 0.22f); lineTo(w * 0.78f, h * 0.58f)
        }
        drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoInfoCirculo(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        drawCircle(color, radius = w * 0.40f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(1.6.dp.toPx()))
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.32f))
        drawLine(color, Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.70f), 1.7.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun IconoErrorCirculo(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        drawCircle(color, radius = w * 0.40f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(1.6.dp.toPx()))
        drawLine(color, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.56f), 1.7.dp.toPx(), StrokeCap.Round)
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.70f))
    }
}

@Composable
private fun IconoRefrescar(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val arc = Path().apply {
            moveTo(w * 0.80f, h * 0.34f)
            cubicTo(w * 0.64f, h * 0.08f, w * 0.20f, h * 0.14f, w * 0.16f, h * 0.50f)
            cubicTo(w * 0.12f, h * 0.84f, w * 0.60f, h * 0.94f, w * 0.82f, h * 0.66f)
        }
        drawPath(arc, color, style = st)
        val punta = Path().apply {
            moveTo(w * 0.84f, h * 0.16f); lineTo(w * 0.82f, h * 0.36f); lineTo(w * 0.62f, h * 0.34f)
        }
        drawPath(punta, color, style = st)
    }
}

@Composable
private fun IconoLlave(color: Color, sizeDp: Int = 22) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val s = 1.8.dp.toPx()
        drawCircle(color, radius = w * 0.20f, center = Offset(w * 0.34f, h * 0.66f), style = Stroke(s))
        drawLine(color, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.84f, h * 0.16f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.70f, h * 0.30f), Offset(w * 0.82f, h * 0.42f), s, StrokeCap.Round)
    }
}

@Composable
private fun IconoAvionPapel(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.12f, h * 0.48f)
            lineTo(w * 0.88f, h * 0.14f)
            lineTo(w * 0.60f, h * 0.88f)
            lineTo(w * 0.46f, h * 0.54f)
            close()
        }
        drawPath(p, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoEnlaceExterno(color: Color, sizeDp: Int = 15) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.7.dp.toPx()
        val caja = Path().apply {
            moveTo(w * 0.54f, h * 0.22f)
            lineTo(w * 0.18f, h * 0.22f)
            lineTo(w * 0.18f, h * 0.82f)
            lineTo(w * 0.78f, h * 0.82f)
            lineTo(w * 0.78f, h * 0.46f)
        }
        drawPath(caja, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.46f, h * 0.54f), Offset(w * 0.86f, h * 0.14f), s, StrokeCap.Round)
        val flecha = Path().apply {
            moveTo(w * 0.60f, h * 0.14f); lineTo(w * 0.86f, h * 0.14f); lineTo(w * 0.86f, h * 0.40f)
        }
        drawPath(flecha, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCheck(color: Color, sizeDp: Int = 12) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.52f); lineTo(w * 0.42f, h * 0.74f); lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(p, color, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCampana(color: Color, sizeDp: Int = 17) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.70f); lineTo(w * 0.28f, h * 0.40f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.14f, w * 0.72f, h * 0.40f)
            lineTo(w * 0.78f, h * 0.70f); close()
        }
        drawPath(p, color, style = st)
        drawLine(color, Offset(w * 0.42f, h * 0.84f), Offset(w * 0.58f, h * 0.84f), 1.6.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun IconoChevron(color: Color, sizeDp: Int = 14) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.36f, h * 0.22f); lineTo(w * 0.66f, h * 0.50f); lineTo(w * 0.36f, h * 0.78f)
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoPin(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.90f)
            cubicTo(w * 0.50f, h * 0.90f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.38f)
            cubicTo(w * 0.82f, h * 0.18f, w * 0.68f, h * 0.08f, w * 0.50f, h * 0.08f)
            cubicTo(w * 0.32f, h * 0.08f, w * 0.18f, h * 0.18f, w * 0.18f, h * 0.38f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.50f, h * 0.90f, w * 0.50f, h * 0.90f)
            close()
        }
        drawPath(p, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.38f), style = Stroke(1.5.dp.toPx()))
    }
}

@Composable
private fun IconoCoche(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val techo = Path().apply {
            moveTo(w * 0.20f, h * 0.50f); lineTo(w * 0.30f, h * 0.26f); lineTo(w * 0.70f, h * 0.26f); lineTo(w * 0.80f, h * 0.50f)
        }
        drawPath(techo, color, style = st)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.10f, h * 0.50f),
            size = Size(w * 0.80f, h * 0.28f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = st
        )
        drawCircle(color, radius = w * 0.055f, center = Offset(w * 0.28f, h * 0.64f))
        drawCircle(color, radius = w * 0.055f, center = Offset(w * 0.72f, h * 0.64f))
    }
}

@Composable
private fun IconoCasa(color: Color) {
    Canvas(modifier = Modifier.size(19.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.48f); lineTo(w * 0.50f, h * 0.18f); lineTo(w * 0.84f, h * 0.48f)
            lineTo(w * 0.84f, h * 0.84f); lineTo(w * 0.16f, h * 0.84f); close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoRuta(color: Color) {
    Canvas(modifier = Modifier.size(19.dp)) {
        val w = size.width; val h = size.height
        drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.26f, h * 0.74f), style = Stroke(1.6.dp.toPx()))
        drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.74f, h * 0.26f), style = Stroke(1.6.dp.toPx()))
        val p = Path().apply {
            moveTo(w * 0.34f, h * 0.66f)
            cubicTo(w * 0.64f, h * 0.66f, w * 0.36f, h * 0.34f, w * 0.66f, h * 0.34f)
        }
        drawPath(p, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun IconoPersona(color: Color) {
    Canvas(modifier = Modifier.size(19.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.30f), style = st)
        val p = Path().apply {
            moveTo(w * 0.18f, h * 0.86f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.86f)
        }
        drawPath(p, color, style = st)
    }
}

// ---------- Previews (las 5 pantallas) ----------

@Preview(showBackground = true, showSystemUi = true, name = "1. Iniciar sesión")
@Composable
private fun IniciarSesionPreview() {
    IniciarSesionContent(
        uiState = LoginUiState(email = "ana@ejemplo.com", contraseña = "password123"),
        onEmailChange = {}, onContraseñaChange = {}, onTogglePassword = {},
        onRecordarChange = {}, onOlvidasteClick = {}, onIniciarSesionClick = {}, onIrARegistro = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Credenciales incorrectas")
@Composable
private fun CredencialesIncorrectasPreview() {
    CredencialesIncorrectasContent(
        uiState = LoginUiState(
            email = "ana@ejemplo.com",
            contraseña = "password123",
            mensajeError = "Correo o contraseña incorrectos"
        ),
        onEmailChange = {}, onContraseñaChange = {}, onTogglePassword = {},
        onRecordarChange = {}, onRecuperarClick = {}, onReintentarClick = {}, onIrARegistro = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Recuperar contraseña")
@Composable
private fun RecuperarContrasenaPreview() {
    RecuperarContrasenaContent(
        uiState = LoginUiState(emailRecuperacion = "ana@ejemplo.com"),
        onVolver = {}, onEmailChange = {}, onEnviarClick = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "4. Instrucciones enviadas")
@Composable
private fun InstruccionesEnviadasPreview() {
    InstruccionesEnviadasContent(
        uiState = LoginUiState(emailRecuperacion = "ana@ejemplo.com"),
        onAbrirCorreo = {}, onVolverALogin = {}, onReenviar = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "5. Inicio de Nexo")
@Composable
private fun InicioNexoPreview() {
    InicioNexoContent(
        uiState = LoginUiState(email = "ana@ejemplo.com"),
        onIrAPerfil = {}
    )
}