package com.example.paradigmasdesoftware.ui.registro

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.modelo.Usuario
import kotlinx.coroutines.delay

// Paleta Nexo (Figma HU-01)
private val NexoBlue = Color(0xFF2F63E8)
private val NexoBlueSoft = Color(0xFFEDF2FE)
private val NexoBlueHighlight = Color(0xFFE3ECFF)
private val NexoNavy = Color(0xFF132544)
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
private val NexoBiciBlue = Color(0xFF2F63E8)
private val NexoMetroGreen = Color(0xFF0EA5A4)

@Composable
fun RegistroScreen(
    viewModel: RegistroViewModel,
    onRegistroExitoso: (Usuario) -> Unit = {},
    onIrAIniciarSesion: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.paso, uiState.segundosReenvio) {
        if (uiState.paso == PasoRegistro.VERIFICAR_CORREO && uiState.segundosReenvio > 0) {
            delay(1000L)
            viewModel.tickReenvio()
        }
    }

    when (uiState.paso) {
        PasoRegistro.BIENVENIDA -> BienvenidaContent(
            onCrearCuentaClick = viewModel::irACrearCuenta,
            onYaTengoCuentaClick = onIrAIniciarSesion
        )

        PasoRegistro.CREAR_CUENTA -> CrearCuentaContent(
            uiState = uiState,
            onVolver = viewModel::volverAtras,
            onNombreChange = viewModel::onNombreChange,
            onEmailChange = viewModel::onEmailChange,
            onContraseñaChange = viewModel::onContraseñaChange,
            onTogglePassword = viewModel::togglePasswordVisible,
            onAceptaTerminosChange = viewModel::onAceptaTerminosChange,
            onContinuarClick = viewModel::registrar,
            onIrAIniciarSesion = onIrAIniciarSesion
        )

        PasoRegistro.VERIFICAR_CORREO -> VerificarCorreoContent(
            uiState = uiState,
            onVolver = viewModel::volverAtras,
            onCodigoChange = viewModel::onCodigoChange,
            onReenviar = viewModel::reenviarCodigo,
            onVerificar = viewModel::verificarCodigo
        )

        PasoRegistro.CODIGO_INVALIDO -> CodigoInvalidoContent(
            uiState = uiState,
            onVolver = viewModel::volverAtras,
            onCodigoChange = viewModel::onCodigoChange,
            onBorrarCodigo = viewModel::borrarCodigo,
            onIntentarDeNuevo = viewModel::reintentarVerificacion,
            onReenviarCodigo = viewModel::reenviarCodigo,
            onCambiarCorreo = viewModel::cambiarCorreo
        )

        PasoRegistro.COMPLETADO -> RegistroCompletadoContent(
            uiState = uiState,
            onEntrarClick = {
                uiState.usuarioRegistrado?.let(onRegistroExitoso)
                    ?: onRegistroExitoso(Usuario(email = uiState.emailMostrar))
            }
        )
    }
}

// ---------- Pantalla 1: Bienvenida ----------

@Composable
private fun BienvenidaContent(
    onCrearCuentaClick: () -> Unit,
    onYaTengoCuentaClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        NexoCabeceraMarca()

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Tu mejor ruta\nempieza aquí.",
            color = NexoTextPrimary,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Compara rutas, precios y calorías. Elige cómo moverte, guarda tus lugares y registra tus vehículos.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Tarjeta ilustración "Comparación de rutas"
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = NexoSurfaceTint
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, NexoBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NexoBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(NexoTextPrimary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(NexoBorder)
                                )
                            }
                            Text(
                                text = "•••",
                                color = NexoHint,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Comparación de rutas",
                            color = NexoTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TarjetaPreviewRuta(
                                etiqueta = "Bici",
                                puntoColor = NexoBiciBlue,
                                precio = "€0",
                                detalle = "45 min · 180 kcal",
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaPreviewRuta(
                                etiqueta = "Metro",
                                puntoColor = NexoMetroGreen,
                                precio = "€1.20",
                                detalle = "18 min · 12 kcal",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(11.dp),
                            color = NexoBlueHighlight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(NexoBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconoPin(color = Color.White, sizeDp = 12)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Ruta óptima",
                                        color = NexoTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "18 min · €1.20 · 12 kcal",
                                        color = NexoTextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TarjetaMetricaPreview("Lugares", "3 guardados", Modifier.weight(1f))
                            TarjetaMetricaPreview("Vehículos", "1 registrado", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onCrearCuentaClick,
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
                text = "Crear mi cuenta",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoFlechaDerecha(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onYaTengoCuentaClick,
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
                text = "Ya tengo una cuenta",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        PieSeguridad(texto = "Registro gratuito · Sin tarjeta")
    }
}

@Composable
private fun TarjetaPreviewRuta(
    etiqueta: String,
    puntoColor: Color,
    precio: String,
    detalle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = NexoSurfaceTint
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(puntoColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = etiqueta,
                    color = puntoColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = precio,
                color = NexoTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = detalle,
                color = NexoTextSecondary,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun TarjetaMetricaPreview(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = NexoSurfaceTint
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = titulo,
                color = NexoTextSecondary,
                fontSize = 9.sp
            )
            Text(
                text = valor,
                color = NexoTextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ---------- Pantalla 2: Crear cuenta (Paso 1 de 3) ----------

@Composable
private fun CrearCuentaContent(
    uiState: RegistroUiState,
    onVolver: () -> Unit,
    onNombreChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onContraseñaChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onAceptaTerminosChange: (Boolean) -> Unit,
    onContinuarClick: () -> Unit,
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
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        CabeceraConPaso(etiquetaPaso = "Paso 1 de 3", pasoActivo = 1, onVolver = onVolver)

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Crea tu cuenta",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Solo necesitamos algunos datos para empezar.",
            color = NexoTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        CampoRegistro(
            etiqueta = "Nombre completo",
            valor = uiState.nombreCompleto,
            onValorChange = onNombreChange,
            placeholder = "Ana Martínez",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando,
            iconoInicio = { color -> IconoPersona(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoRegistro(
            etiqueta = "Correo electrónico",
            valor = uiState.email,
            onValorChange = onEmailChange,
            placeholder = "ana@ejemplo.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            enabled = !uiState.cargando,
            iconoInicio = { color -> IconoCorreo(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoRegistro(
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
            iconoInicio = { color -> IconoCandado(color = color, sizeDp = 18) }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "8 caracteres, una mayúscula y un número.",
            color = NexoTextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Pill "Contraseña segura y fácil de recordar"
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = NexoSurfaceTint
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoEscudoCheck(color = NexoSuccess, sizeDp = 16)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Contraseña segura y fácil de recordar",
                    color = NexoSuccess,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Checkbox Términos de uso
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAceptaTerminosChange(!uiState.aceptaTerminos) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexoCheckbox(checked = uiState.aceptaTerminos)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = NexoTextSecondary)) { append("Acepto los ") }
                    withStyle(SpanStyle(color = NexoBlue, fontWeight = FontWeight.Medium)) { append("Términos de uso") }
                    withStyle(SpanStyle(color = NexoTextSecondary)) { append(" y la ") }
                    withStyle(SpanStyle(color = NexoBlue, fontWeight = FontWeight.Medium)) { append("Política de privacidad.") }
                },
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        if (uiState.mensajeError != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = NexoDangerSoft,
                border = BorderStroke(1.dp, NexoDangerBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoErrorCirculo(color = NexoDanger, sizeDp = 16)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.mensajeError,
                        color = NexoDanger,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onContinuarClick,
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
                    text = "Continuar",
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
                text = "¿Ya tienes una cuenta? ",
                color = NexoTextSecondary,
                fontSize = 13.sp
            )
            Text(
                text = "Iniciar sesión",
                color = NexoBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onIrAIniciarSesion)
            )
        }
    }
}

// ---------- Pantalla 3: Verificar correo (Paso 2 de 3) ----------

@Composable
private fun VerificarCorreoContent(
    uiState: RegistroUiState,
    onVolver: () -> Unit,
    onCodigoChange: (String) -> Unit,
    onReenviar: () -> Unit,
    onVerificar: () -> Unit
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
        CabeceraConPaso(etiquetaPaso = "Paso 2 de 3", pasoActivo = 2, onVolver = onVolver)

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = NexoBlueSoft
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconoCorreo(color = NexoBlue, sizeDp = 22)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Revisa tu correo",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Enviamos un código de 6 dígitos a\n${uiState.emailMostrar}.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Código de verificación",
            color = NexoTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        CajasOtpInput(
            codigo = uiState.codigoVerificacion,
            onCodigoChange = onCodigoChange,
            esError = false
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Escríbelo o pégalo aquí. El código caduca en 10 minutos.",
            color = NexoTextSecondary,
            fontSize = 11.sp
        )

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
                        text = "Correo enviado",
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Si no lo ves, revisa la carpeta de spam.",
                        color = NexoTextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val tiempoFormato = "00:${uiState.segundosReenvio.toString().padStart(2, '0')}"
        Text(
            text = if (uiState.segundosReenvio > 0) {
                "¿No llegó? Reenviar en $tiempoFormato"
            } else {
                "¿No llegó? Reenviar código"
            },
            color = if (uiState.segundosReenvio > 0) NexoTextSecondary else NexoBlue,
            fontSize = 13.sp,
            fontWeight = if (uiState.segundosReenvio > 0) FontWeight.Normal else FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = uiState.segundosReenvio == 0, onClick = onReenviar)
                .padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(44.dp))

        Button(
            onClick = onVerificar,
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
                text = "Verificar correo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoFlechaDerecha(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(14.dp))

        PieSeguridad(texto = "Nunca compartiremos tu código")
    }
}

// ---------- Pantalla 4: Código no válido ----------

@Composable
private fun CodigoInvalidoContent(
    uiState: RegistroUiState,
    onVolver: () -> Unit,
    onCodigoChange: (String) -> Unit,
    onBorrarCodigo: () -> Unit,
    onIntentarDeNuevo: () -> Unit,
    onReenviarCodigo: () -> Unit,
    onCambiarCorreo: () -> Unit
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
        CabeceraConPaso(etiquetaPaso = "Paso 2 de 3", pasoActivo = 2, onVolver = onVolver)

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = NexoDangerSoft
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconoEquisCirculo(color = NexoDanger, sizeDp = 22)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "No pudimos verificarlo",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Revisa el código e inténtalo de nuevo.",
            color = NexoTextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Código de verificación",
                color = NexoTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Borrar código",
                color = NexoBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onBorrarCodigo)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        CajasOtpInput(
            codigo = uiState.codigoVerificacion,
            onCodigoChange = onCodigoChange,
            esError = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoErrorCirculo(color = NexoDanger, sizeDp = 14)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Ese código no coincide. Comprueba los 6 dígitos.",
                color = NexoDanger,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = NexoDangerSoft
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                IconoErrorCirculo(color = NexoDanger, sizeDp = 18)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "¿El código caducó?",
                        color = NexoDanger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Solicita uno nuevo. Solo funcionará el último que recibas.",
                        color = NexoTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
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
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Antes de continuar",
                    color = NexoTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Verifica que el correo sea ${uiState.emailMostrar} y evita espacios al copiar el código.",
                    color = NexoTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onIntentarDeNuevo,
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
                text = "Intentar de nuevo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoRefrescar(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onReenviarCodigo,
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
            IconoCorreo(color = NexoTextPrimary, sizeDp = 17)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reenviar un código nuevo",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Cambiar correo electrónico",
            color = NexoBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onCambiarCorreo)
                .padding(vertical = 4.dp)
        )
    }
}

// ---------- Pantalla 5: Registro completado ----------

@Composable
private fun RegistroCompletadoContent(
    uiState: RegistroUiState,
    onEntrarClick: () -> Unit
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
            Surface(
                shape = RoundedCornerShape(50),
                color = NexoSuccessSoft
            ) {
                Text(
                    text = "Completado",
                    color = NexoSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier.size(134.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = NexoSuccessSoft, radius = size.minDimension * 0.44f)
                drawCircle(
                    color = Color(0xFFF59E0B),
                    radius = 4.dp.toPx(),
                    center = Offset(size.width * 0.14f, size.height * 0.25f)
                )
                drawCircle(
                    color = Color(0xFF7C3AED),
                    radius = 3.5.dp.toPx(),
                    center = Offset(size.width * 0.87f, size.height * 0.22f)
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
            text = "¡Tu cuenta está lista!",
            color = NexoTextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Correo verificado. Ya puedes entrar y\nempezar a usar Nexo.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NexoNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.iniciales,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.nombreMostrar,
                        color = NexoTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = uiState.emailMostrar,
                        color = NexoTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NexoSuccessSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoCheck(color = NexoSuccess, sizeDp = 11)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Verificado",
                            color = NexoSuccess,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NexoSurfaceTint
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Todo preparado para ti",
                    color = NexoTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                FilaPreparado(
                    titulo = "Tu espacio ya está creado",
                    subtitulo = "Empieza con una vista limpia y organizada.",
                    icono = { IconoCuadricula(color = NexoBlue, sizeDp = 16) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                FilaPreparado(
                    titulo = "Personalízalo cuando quieras",
                    subtitulo = "Te guiaremos dentro de la aplicación.",
                    icono = { IconoAjustes(color = NexoBlue, sizeDp = 16) }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onEntrarClick,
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
                text = "Entrar a Nexo",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoFlechaDerecha(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(14.dp))

        PieSeguridad(texto = "Sesión protegida y datos cifrados")
    }
}

// ---------- Componentes reutilizables ----------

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
                val w = size.width
                val h = size.height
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
private fun CabeceraConPaso(
    etiquetaPaso: String,
    pasoActivo: Int,
    onVolver: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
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
                text = etiquetaPaso,
                color = NexoTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < pasoActivo) NexoBlue else NexoBorder)
                )
            }
        }
    }
}

@Composable
private fun CampoRegistro(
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
    iconoInicio: @Composable (Color) -> Unit
) {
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
            leadingIcon = { iconoInicio(NexoTextSecondary) },
            trailingIcon = if (esPassword && onTogglePassword != null) {
                {
                    Box(
                        modifier = Modifier
                            .clickable(onClick = onTogglePassword)
                            .padding(8.dp)
                    ) {
                        IconoOjo(
                            visible = passwordVisible,
                            color = NexoTextSecondary,
                            sizeDp = 18
                        )
                    }
                }
            } else {
                null
            },
            placeholder = {
                Text(text = placeholder, color = NexoHint, fontSize = 14.sp)
            },
            visualTransformation = if (esPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = NexoSurfaceTint,
                focusedBorderColor = NexoBlue,
                unfocusedBorderColor = NexoBorder,
                focusedTextColor = NexoTextPrimary,
                unfocusedTextColor = NexoTextPrimary,
                cursorColor = NexoBlue
            )
        )
    }
}

@Composable
private fun CajasOtpInput(
    codigo: String,
    onCodigoChange: (String) -> Unit,
    esError: Boolean
) {
    BasicTextField(
        value = codigo,
        onValueChange = { onCodigoChange(it.filter { ch -> ch.isDigit() }.take(6)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(6) { index ->
                    val digito = codigo.getOrNull(index)?.toString() ?: ""
                    val estaEnfocado = !esError && (codigo.length == index || (codigo.length == 6 && index == 5))
                    val bordeColor = when {
                        esError -> NexoDanger
                        estaEnfocado -> NexoBlue
                        digito.isNotEmpty() -> NexoTextPrimary
                        else -> NexoBorder
                    }
                    val fondoColor = if (esError) NexoDangerFieldBg else Color.White

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(fondoColor)
                            .border(
                                width = if (estaEnfocado || esError) 1.6.dp else 1.2.dp,
                                color = bordeColor,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = digito,
                            color = if (esError) NexoDanger else NexoTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    )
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
        if (checked) {
            IconoCheck(color = Color.White, sizeDp = 12)
        }
    }
}

@Composable
private fun FilaPreparado(
    titulo: String,
    subtitulo: String,
    icono: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = RoundedCornerShape(9.dp),
            color = NexoBlueSoft
        ) {
            Box(contentAlignment = Alignment.Center) { icono() }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = titulo,
                color = NexoTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitulo,
                color = NexoTextSecondary,
                fontSize = 11.sp
            )
        }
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
private fun IconoPersona(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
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
        val solapa = Path().apply {
            moveTo(w * 0.16f, h * 0.28f); lineTo(w * 0.50f, h * 0.54f); lineTo(w * 0.84f, h * 0.28f)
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
private fun IconoEscudoCheck(color: Color, sizeDp: Int = 16) {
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
private fun IconoEquisCirculo(color: Color, sizeDp: Int = 22) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val s = 1.8.dp.toPx()
        drawCircle(color, radius = w * 0.40f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(s))
        drawLine(color, Offset(w * 0.35f, h * 0.35f), Offset(w * 0.65f, h * 0.65f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.65f, h * 0.35f), Offset(w * 0.35f, h * 0.65f), s, StrokeCap.Round)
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
private fun IconoPin(color: Color, sizeDp: Int = 12) {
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
    }
}

@Composable
private fun IconoCuadricula(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.6.dp.toPx())
        val r = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val sq = Size(w * 0.32f, h * 0.32f)
        drawRoundRect(color, Offset(w * 0.12f, h * 0.12f), sq, r, style = st)
        drawRoundRect(color, Offset(w * 0.56f, h * 0.12f), sq, r, style = st)
        drawRoundRect(color, Offset(w * 0.12f, h * 0.56f), sq, r, style = st)
        drawRoundRect(color, Offset(w * 0.56f, h * 0.56f), sq, r, style = st)
    }
}

@Composable
private fun IconoAjustes(color: Color, sizeDp: Int = 16) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.6.dp.toPx()
        drawLine(color, Offset(w * 0.14f, h * 0.32f), Offset(w * 0.86f, h * 0.32f), s, StrokeCap.Round)
        drawCircle(Color.White, radius = w * 0.11f, center = Offset(w * 0.36f, h * 0.32f))
        drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.36f, h * 0.32f), style = Stroke(s))
        drawLine(color, Offset(w * 0.14f, h * 0.68f), Offset(w * 0.86f, h * 0.68f), s, StrokeCap.Round)
        drawCircle(Color.White, radius = w * 0.11f, center = Offset(w * 0.64f, h * 0.68f))
        drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.64f, h * 0.68f), style = Stroke(s))
    }
}

// ---------- Previews (las 5 pantallas) ----------

@Preview(showBackground = true, showSystemUi = true, name = "1. Bienvenida")
@Composable
private fun BienvenidaPreview() {
    BienvenidaContent(onCrearCuentaClick = {}, onYaTengoCuentaClick = {})
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Crear cuenta")
@Composable
private fun CrearCuentaPreview() {
    CrearCuentaContent(
        uiState = RegistroUiState(nombreCompleto = "Ana Martínez", email = "ana@ejemplo.com", contraseña = "password123"),
        onVolver = {}, onNombreChange = {}, onEmailChange = {}, onContraseñaChange = {},
        onTogglePassword = {}, onAceptaTerminosChange = {}, onContinuarClick = {}, onIrAIniciarSesion = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Verificar correo")
@Composable
private fun VerificarCorreoPreview() {
    VerificarCorreoContent(
        uiState = RegistroUiState(email = "ana@ejemplo.com", codigoVerificacion = "482"),
        onVolver = {}, onCodigoChange = {}, onReenviar = {}, onVerificar = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "4. Código no válido")
@Composable
private fun CodigoInvalidoPreview() {
    CodigoInvalidoContent(
        uiState = RegistroUiState(email = "ana@ejemplo.com", codigoVerificacion = "482160"),
        onVolver = {}, onCodigoChange = {}, onBorrarCodigo = {}, onIntentarDeNuevo = {},
        onReenviarCodigo = {}, onCambiarCorreo = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "5. Registro completado")
@Composable
private fun RegistroCompletadoPreview() {
    RegistroCompletadoContent(
        uiState = RegistroUiState(nombreCompleto = "Ana Martínez", email = "ana@ejemplo.com"),
        onEntrarClick = {}
    )
}