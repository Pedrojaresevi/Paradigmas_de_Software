package com.example.paradigmasdesoftware.ui.perfil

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta Nexo (Figma HU-03)
private val NexoBlue = Color(0xFF2F63E8)
private val NexoBlueSoft = Color(0xFFEDF2FE)
private val NexoNavy = Color(0xFF132544)
private val NexoNavySoft = Color(0xFF2B3F61)
private val NexoBg = Color(0xFFF6F8FC)
private val NexoSurfaceTint = Color(0xFFF3F6FB)
private val NexoBorder = Color(0xFFE5EAF2)
private val NexoTextPrimary = Color(0xFF162033)
private val NexoTextSecondary = Color(0xFF64748B)
private val NexoChevron = Color(0xFF94A3B8)
private val NexoDanger = Color(0xFFD9383A)
private val NexoDangerSoft = Color(0xFFFEEFEF)
private val NexoDangerBorder = Color(0xFFF6C6C6)
private val NexoSuccess = Color(0xFF149E5A)
private val NexoSuccessSoft = Color(0xFFE7F7EE)
private val NexoScrim = Color(0xFF1A2847).copy(alpha = 0.55f)

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel,
    onVolver: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onIrAIniciarSesion: () -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onSesionExpirada: () -> Unit = {},
    onIrAInicio: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.sesionExpirada) {
        if (uiState.sesionExpirada) {
            onSesionExpirada()
        }
    }

    if (uiState.sesionCerrada) {
        SesionCerradaContent(
            onIrAIniciarSesion = onIrAIniciarSesion,
            onIrARegistro = onIrARegistro
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            CuentaYAjustesContent(
                uiState = uiState,
                onVolver = onVolver,
                onEditarPerfil = onEditarPerfil,
                onSolicitarCerrarSesion = viewModel::onSolicitarCerrarSesion,
                onIrAInicio = onIrAInicio
            )

            if (uiState.mostrarConfirmacionCierre) {
                ConfirmarCierreOverlay(
                    uiState = uiState,
                    onCancelar = viewModel::onCancelarCierreSesion,
                    onConfirmar = viewModel::confirmarCerrarSesion
                )
            }
        }
    }
}

// ---------- Pantalla 1: Cuenta y ajustes ----------

@Composable
private fun CuentaYAjustesContent(
    uiState: PerfilUiState,
    onVolver: () -> Unit,
    onEditarPerfil: () -> Unit,
    onSolicitarCerrarSesion: () -> Unit,
    onIrAInicio: () -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { NexoPerfilBottomBar(onIrAInicio = onIrAInicio) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Barra superior: botón atrás + "Mi perfil"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(38.dp)
                        .clickable(onClick = onVolver),
                    shape = CircleShape,
                    color = NexoSurfaceTint
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoFlechaAtras(color = NexoTextPrimary)
                    }
                }
                Text(
                    text = "Mi perfil",
                    color = NexoTextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Cuenta y ajustes",
                color = NexoTextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Administra tu perfil, seguridad y preferencias.",
                color = NexoTextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Tarjeta oscura del usuario
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NexoNavy
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NexoBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.iniciales,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.nombreUsuario,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.email,
                            color = Color(0xFFB6C3DA),
                            fontSize = 12.sp
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onEditarPerfil),
                        shape = RoundedCornerShape(10.dp),
                        color = NexoNavySoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconoLapiz(color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            EtiquetaSeccion("PREFERENCIAS")
            Spacer(modifier = Modifier.height(10.dp))
            TarjetaGrupoOpciones {
                FilaAjuste(
                    titulo = "Notificaciones",
                    subtitulo = "Recordatorios y novedades",
                    icono = { IconoCampana(color = NexoBlue) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = NexoBorder
                )
                FilaAjuste(
                    titulo = "Apariencia",
                    subtitulo = "Tema claro",
                    icono = { IconoApariencia(color = NexoBlue) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = NexoBorder
                )
                FilaAjuste(
                    titulo = "Idioma",
                    subtitulo = "Español",
                    icono = { IconoIdioma(color = NexoBlue) }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            EtiquetaSeccion("SEGURIDAD Y ACCESO")
            Spacer(modifier = Modifier.height(10.dp))
            TarjetaGrupoOpciones {
                FilaAjuste(
                    titulo = "Seguridad de la cuenta",
                    subtitulo = "Contraseña y acceso",
                    badge = "Protegida",
                    icono = { IconoEscudo(color = NexoBlue) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = NexoBorder
                )
                FilaAjuste(
                    titulo = "Ayuda y soporte",
                    subtitulo = "Centro de ayuda de Nexo",
                    icono = { IconoAyuda(color = NexoBlue) }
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
                    Text(
                        text = uiState.mensajeError,
                        color = NexoDanger,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Botón tarjeta rojo "Cerrar sesión"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !uiState.cargando, onClick = onSolicitarCerrarSesion),
                shape = RoundedCornerShape(14.dp),
                color = NexoDangerSoft,
                border = BorderStroke(1.dp, NexoDangerBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoSalir(color = NexoDanger)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Cerrar sesión",
                        color = NexoDanger,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconoChevron(color = NexoDanger)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ---------- Pantalla 2: Modal Confirmar cierre de sesión ----------

@Composable
private fun ConfirmarCierreOverlay(
    uiState: PerfilUiState,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexoScrim)
            .clickable(enabled = !uiState.cargando, onClick = onCancelar),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tirador superior
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFCBD5E1))
                )

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = NexoDangerSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoSalir(color = NexoDanger, sizeDp = 24)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "¿Cerrar sesión?",
                    color = NexoTextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Saldrás de tu cuenta en este dispositivo. Tus datos y proyectos seguirán guardados.",
                    color = NexoTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Resumen cuenta
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NexoSurfaceTint
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(NexoNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.iniciales,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = uiState.nombreUsuario,
                                color = NexoTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = uiState.email,
                                color = NexoTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Aviso informativo azul
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = NexoBlueSoft
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoEscudo(color = NexoBlue, sizeDp = 16)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Podrás volver a iniciar sesión cuando quieras.",
                            color = NexoTextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botones Cancelar y Cerrar sesión
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelar,
                        enabled = !uiState.cargando,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NexoBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = NexoTextPrimary
                        )
                    ) {
                        Text(
                            text = "Cancelar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onConfirmar,
                        enabled = !uiState.cargando,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NexoDanger,
                            contentColor = Color.White,
                            disabledContainerColor = NexoDanger.copy(alpha = 0.6f)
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
                                text = "Cerrar sesión",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

// ---------- Pantalla 3: Sesión cerrada ----------

@Composable
private fun SesionCerradaContent(
    onIrAIniciarSesion: () -> Unit,
    onIrARegistro: () -> Unit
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
        // Cabecera Nexo + badge "Fuera de tu cuenta"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NexoBrandMark()
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Nexo",
                    color = NexoTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = NexoSurfaceTint
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoSalir(color = NexoTextSecondary, sizeDp = 12)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Fuera de tu cuenta",
                        color = NexoTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Ilustración central verde
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = NexoSuccessSoft,
                    radius = size.minDimension * 0.44f
                )
                drawCircle(
                    color = Color(0xFFF59E0B),
                    radius = 4.dp.toPx(),
                    center = Offset(size.width * 0.13f, size.height * 0.24f)
                )
                drawCircle(
                    color = Color(0xFF7C3AED),
                    radius = 3.5.dp.toPx(),
                    center = Offset(size.width * 0.88f, size.height * 0.21f)
                )
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(NexoSuccess),
                contentAlignment = Alignment.Center
            ) {
                IconoSalir(color = Color.White, sizeDp = 28)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Sesión cerrada",
            color = NexoTextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Has salido de Nexo correctamente. Tu cuenta y tus datos están seguros.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Tarjeta "Tu información está segura"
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
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = NexoSuccessSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoEscudo(color = NexoSuccess, sizeDp = 18)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tu información está segura",
                        color = NexoTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Cerramos el acceso en este dispositivo.",
                        color = NexoTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NexoSuccessSoft
                ) {
                    Text(
                        text = "Listo",
                        color = NexoSuccess,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tarjeta "Cuando quieras volver"
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NexoSurfaceTint
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Cuando quieras volver",
                    color = NexoTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = NexoBlueSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconoSalir(color = NexoBlue, sizeDp = 14)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Inicia sesión para recuperar tu espacio tal como lo dejaste.",
                        color = NexoTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onIrAIniciarSesion,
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
                text = "Iniciar sesión  →",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onIrARegistro,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NexoBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = NexoTextPrimary
            )
        ) {
            Text(
                text = "Crear una cuenta",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoCandadoPequeno(color = NexoChevron)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Acceso seguro y datos cifrados",
                color = NexoTextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

// ---------- Componentes reutilizables ----------

@Composable
private fun EtiquetaSeccion(texto: String) {
    Text(
        text = texto,
        color = NexoTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.7.sp
    )
}

@Composable
private fun TarjetaGrupoOpciones(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, NexoBorder)
    ) {
        Column { content() }
    }
}

@Composable
private fun FilaAjuste(
    titulo: String,
    subtitulo: String,
    badge: String? = null,
    icono: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(11.dp),
            color = NexoBlueSoft
        ) {
            Box(contentAlignment = Alignment.Center) { icono() }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                color = NexoTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitulo,
                color = NexoTextSecondary,
                fontSize = 12.sp
            )
        }

        if (badge != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = NexoSuccessSoft
            ) {
                Text(
                    text = badge,
                    color = NexoSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            IconoChevron(color = NexoChevron)
        }
    }
}

@Composable
private fun NexoPerfilBottomBar(onIrAInicio: () -> Unit) {
    Surface(color = Color.White) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = NexoBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemNav(
                    texto = "Inicio",
                    activo = false,
                    modifier = Modifier.weight(1f),
                    icono = { IconoCasa(NexoTextSecondary) },
                    onClick = onIrAInicio
                )
                ItemNav(
                    texto = "Proyectos",
                    activo = false,
                    modifier = Modifier.weight(1f),
                    icono = { IconoCarpeta(NexoTextSecondary) },
                    onClick = {}
                )
                ItemNav(
                    texto = "Actividad",
                    activo = false,
                    modifier = Modifier.weight(1f),
                    icono = { IconoBarras(NexoTextSecondary) },
                    onClick = {}
                )
                ItemNav(
                    texto = "Perfil",
                    activo = true,
                    modifier = Modifier.weight(1f),
                    icono = { IconoPersona(NexoBlue) },
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun ItemNav(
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
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = texto,
            color = if (activo) NexoBlue else NexoTextSecondary,
            fontSize = 11.sp,
            fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun NexoBrandMark() {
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
}

// ---------- Iconos vectoriales en Canvas ----------

@Composable
private fun IconoFlechaAtras(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val s = 1.8.dp.toPx()
        drawLine(color, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), s, StrokeCap.Round)
        val p = Path().apply {
            moveTo(w * 0.46f, h * 0.24f)
            lineTo(w * 0.20f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.76f)
        }
        drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoLapiz(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.68f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.32f)
            lineTo(w * 0.34f, h * 0.84f)
            lineTo(w * 0.14f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.66f)
            close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCampana(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.70f)
            lineTo(w * 0.28f, h * 0.40f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.14f, w * 0.72f, h * 0.40f)
            lineTo(w * 0.78f, h * 0.70f)
            close()
        }
        drawPath(p, color, style = st)
        drawLine(color, Offset(w * 0.42f, h * 0.84f), Offset(w * 0.58f, h * 0.84f), 1.7.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun IconoApariencia(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        drawCircle(color, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(1.7.dp.toPx()))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.40f))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.62f, h * 0.40f))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.62f))
    }
}

@Composable
private fun IconoIdioma(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val s = 1.6.dp.toPx()
        val p = Path().apply {
            moveTo(w * 0.20f, h * 0.82f)
            lineTo(w * 0.46f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.82f)
        }
        drawPath(p, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.30f, h * 0.62f), Offset(w * 0.62f, h * 0.62f), s, StrokeCap.Round)
    }
}

@Composable
private fun IconoEscudo(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.26f)
            lineTo(w * 0.84f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.72f, w * 0.68f, h * 0.84f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.84f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.26f)
            close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val check = Path().apply {
            moveTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.60f)
            lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(check, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoAyuda(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.50f), style = st)
        val q = Path().apply {
            moveTo(w * 0.40f, h * 0.38f)
            cubicTo(w * 0.40f, h * 0.24f, w * 0.62f, h * 0.24f, w * 0.62f, h * 0.40f)
            cubicTo(w * 0.62f, h * 0.48f, w * 0.50f, h * 0.50f, w * 0.50f, h * 0.58f)
        }
        drawPath(q, color, style = st)
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.70f))
    }
}

@Composable
private fun IconoSalir(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val puerta = Path().apply {
            moveTo(w * 0.44f, h * 0.16f)
            lineTo(w * 0.18f, h * 0.16f)
            lineTo(w * 0.18f, h * 0.84f)
            lineTo(w * 0.44f, h * 0.84f)
        }
        drawPath(puerta, color, style = st)
        drawLine(color, Offset(w * 0.38f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), 1.8.dp.toPx(), StrokeCap.Round)
        val flecha = Path().apply {
            moveTo(w * 0.66f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.50f)
            lineTo(w * 0.66f, h * 0.70f)
        }
        drawPath(flecha, color, style = st)
    }
}

@Composable
private fun IconoChevron(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.36f, h * 0.22f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.78f)
        }
        drawPath(p, color, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCandadoPequeno(color: Color) {
    Canvas(modifier = Modifier.size(13.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.60f, h * 0.42f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = st
        )
        val arco = Path().apply {
            moveTo(w * 0.34f, h * 0.46f)
            lineTo(w * 0.34f, h * 0.32f)
            cubicTo(w * 0.34f, h * 0.14f, w * 0.66f, h * 0.14f, w * 0.66f, h * 0.32f)
            lineTo(w * 0.66f, h * 0.46f)
        }
        drawPath(arco, color, style = st)
    }
}

@Composable
private fun IconoCasa(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.48f)
            lineTo(w * 0.84f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.84f)
            close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCarpeta(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.14f, h * 0.28f)
            lineTo(w * 0.40f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.38f)
            lineTo(w * 0.86f, h * 0.38f)
            lineTo(w * 0.86f, h * 0.80f)
            lineTo(w * 0.14f, h * 0.80f)
            close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoBarras(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val s = 1.9.dp.toPx()
        drawLine(color, Offset(w * 0.24f, h * 0.80f), Offset(w * 0.24f, h * 0.52f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.80f), Offset(w * 0.50f, h * 0.24f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.76f, h * 0.80f), Offset(w * 0.76f, h * 0.42f), s, StrokeCap.Round)
    }
}

@Composable
private fun IconoPersona(color: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.30f), style = st)
        val hombros = Path().apply {
            moveTo(w * 0.16f, h * 0.86f)
            cubicTo(w * 0.16f, h * 0.60f, w * 0.84f, h * 0.60f, w * 0.84f, h * 0.86f)
        }
        drawPath(hombros, color, style = st)
    }
}

// ---------- Previews ----------

@Preview(showBackground = true, showSystemUi = true, name = "1. Cuenta y ajustes")
@Composable
private fun CuentaYAjustesPreview() {
    CuentaYAjustesContent(
        uiState = PerfilUiState(nombreUsuario = "Ana Martínez", email = "ana@ejemplo.com"),
        onVolver = {},
        onEditarPerfil = {},
        onSolicitarCerrarSesion = {},
        onIrAInicio = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Confirmar cierre de sesión")
@Composable
private fun ConfirmarCierrePreview() {
    Box(modifier = Modifier.fillMaxSize()) {
        CuentaYAjustesContent(
            uiState = PerfilUiState(nombreUsuario = "Ana Martínez", email = "ana@ejemplo.com"),
            onVolver = {},
            onEditarPerfil = {},
            onSolicitarCerrarSesion = {},
            onIrAInicio = {}
        )
        ConfirmarCierreOverlay(
            uiState = PerfilUiState(
                nombreUsuario = "Ana Martínez",
                email = "ana@ejemplo.com",
                mostrarConfirmacionCierre = true
            ),
            onCancelar = {},
            onConfirmar = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Sesión cerrada")
@Composable
private fun SesionCerradaPreview() {
    SesionCerradaContent(
        onIrAIniciarSesion = {},
        onIrARegistro = {}
    )
}