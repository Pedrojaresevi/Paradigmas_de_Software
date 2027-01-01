package com.example.paradigmasdesoftware.ui.cuenta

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

// Paleta Nexo (Figma HU-04)
private val NexoBlue = Color(0xFF2F63E8)
private val NexoBlueSoft = Color(0xFFEDF2FE)
private val NexoNavy = Color(0xFF132544)
private val NexoNavySoft = Color(0xFF2B3F61)
private val NexoSurfaceTint = Color(0xFFF3F6FB)
private val NexoBorder = Color(0xFFE5EAF2)
private val NexoTextPrimary = Color(0xFF162033)
private val NexoTextSecondary = Color(0xFF64748B)
private val NexoHint = Color(0xFF94A3B8)
private val NexoDanger = Color(0xFFD9383A)
private val NexoDangerSoft = Color(0xFFFEEFEF)
private val NexoDangerIconBg = Color(0xFFFCE2E2)
private val NexoDangerBorder = Color(0xFFF6C6C6)
private val NexoSuccess = Color(0xFF149E5A)
private val NexoSuccessSoft = Color(0xFFE7F7EE)
private val NexoScrim = Color(0xFF1A2847).copy(alpha = 0.55f)

@Composable
fun EliminarCuentaScreen(
    viewModel: EliminarCuentaViewModel,
    onVolver: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onCerrarSesionClick: () -> Unit = {},
    onIrARegistro: () -> Unit = {},
    onIrAIniciarSesion: () -> Unit = {},
    onIrAInicio: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.paso) {
        PasoEliminarCuenta.CUENTA_Y_AJUSTES -> CuentaConZonaPeligroContent(
            uiState = uiState,
            onVolver = onVolver,
            onEditarPerfil = onEditarPerfil,
            onCerrarSesionClick = onCerrarSesionClick,
            onEliminarCuentaClick = viewModel::irAAdvertencia,
            onIrAInicio = onIrAInicio
        )

        PasoEliminarCuenta.ADVERTENCIA -> AdvertenciaEliminacionContent(
            uiState = uiState,
            onVolver = viewModel::volverACuentaYAjustes,
            onContinuarClick = viewModel::abrirConfirmacion,
            onCancelarClick = viewModel::volverACuentaYAjustes
        )

        PasoEliminarCuenta.CONFIRMAR_ELIMINACION -> Box(modifier = Modifier.fillMaxSize()) {
            AdvertenciaEliminacionContent(
                uiState = uiState,
                onVolver = viewModel::volverACuentaYAjustes,
                onContinuarClick = {},
                onCancelarClick = {}
            )
            ConfirmarEliminacionOverlay(
                uiState = uiState,
                onTextoChange = viewModel::onTextoConfirmacionChange,
                onCheckChange = viewModel::onEntiendePermanenciaChange,
                onCancelar = viewModel::cancelarConfirmacion,
                onConfirmar = viewModel::confirmarEliminacion
            )
        }

        PasoEliminarCuenta.CUENTA_ELIMINADA -> CuentaEliminadaContent(
            onCrearCuentaNueva = onIrARegistro,
            onIrAIniciarSesion = onIrAIniciarSesion
        )
    }
}

// ---------- Pantalla 1: Cuenta y ajustes (con Zona de peligro) ----------

@Composable
private fun CuentaConZonaPeligroContent(
    uiState: EliminarCuentaUiState,
    onVolver: () -> Unit,
    onEditarPerfil: () -> Unit,
    onCerrarSesionClick: () -> Unit,
    onEliminarCuentaClick: () -> Unit,
    onIrAInicio: () -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { NexoBottomBarPerfil(onIrAInicio = onIrAInicio) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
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

            EtiquetaSeccion("PREFERENCIAS", NexoTextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            TarjetaGrupo {
                FilaAjuste(
                    titulo = "Notificaciones",
                    subtitulo = "Recordatorios y novedades",
                    iconoBg = NexoBlueSoft,
                    icono = { IconoCampana(NexoBlue) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = NexoBorder
                )
                FilaAjuste(
                    titulo = "Apariencia",
                    subtitulo = "Tema claro",
                    iconoBg = NexoBlueSoft,
                    icono = { IconoApariencia(NexoBlue) }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            EtiquetaSeccion("SEGURIDAD Y ACCESO", NexoTextSecondary)
            Spacer(modifier = Modifier.height(10.dp))
            TarjetaGrupo {
                FilaAjuste(
                    titulo = "Seguridad de la cuenta",
                    subtitulo = "Contraseña y acceso",
                    badge = "Protegida",
                    iconoBg = NexoBlueSoft,
                    icono = { IconoEscudoCheck(NexoBlue) }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = NexoBorder
                )
                FilaAjuste(
                    titulo = "Cerrar sesión",
                    subtitulo = "Salir de este dispositivo",
                    iconoBg = NexoSurfaceTint,
                    icono = { IconoSalir(NexoTextSecondary) },
                    onClick = onCerrarSesionClick
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Sección ZONA DE PELIGRO
            EtiquetaSeccion("ZONA DE PELIGRO", NexoDanger)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEliminarCuentaClick),
                shape = RoundedCornerShape(16.dp),
                color = NexoDangerSoft,
                border = BorderStroke(1.dp, NexoDangerBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(11.dp),
                        color = NexoDangerIconBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconoPapelera(color = NexoDanger, sizeDp = 18)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Eliminar cuenta",
                            color = NexoDanger,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Borra tu cuenta y todos tus datos",
                            color = NexoTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    IconoChevron(color = NexoDanger)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ---------- Pantalla 2: Advertencia (Eliminar tu cuenta) ----------

@Composable
private fun AdvertenciaEliminacionContent(
    uiState: EliminarCuentaUiState,
    onVolver: () -> Unit,
    onContinuarClick: () -> Unit,
    onCancelarClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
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
                    IconoFlechaAtras(color = NexoTextPrimary)
                }
            }
            Text(
                text = "Eliminar cuenta",
                color = NexoTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = NexoDangerSoft
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconoTrianguloAlerta(color = NexoDanger, sizeDp = 22)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Eliminar tu cuenta",
            color = NexoTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Esta acción es permanente y no se puede deshacer.",
            color = NexoTextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Tarjeta cuenta que se eliminará
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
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
                        .size(40.dp)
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
                Column(modifier = Modifier.weight(1f)) {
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NexoDangerIconBg
                ) {
                    Text(
                        text = "Se eliminará",
                        color = NexoDanger,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tarjeta "Qué se eliminará"
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, NexoBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Qué se eliminará",
                    color = NexoTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                FilaQueSeElimina(
                    texto = "Tu perfil y tus datos personales",
                    icono = { IconoPersona(NexoDanger, 15) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                FilaQueSeElimina(
                    texto = "Tus rutas, lugares guardados y vehículos",
                    icono = { IconoPin(NexoDanger, 15) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                FilaQueSeElimina(
                    texto = "Tus preferencias y configuración",
                    icono = { IconoAjustes(NexoDanger, 15) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Aviso rojo "No podrás recuperar esta cuenta"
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
                IconoTrianguloAlerta(color = NexoDanger, sizeDp = 17)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "No podrás recuperar esta cuenta",
                        color = NexoDanger,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Si vuelves a Nexo más adelante, tendrás que crear una cuenta nueva.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(34.dp))

        Button(
            onClick = onContinuarClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NexoDanger,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Continuar con la eliminación",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconoFlechaDerecha(color = Color.White, sizeDp = 16)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onCancelarClick,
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
                text = "Cancelar y conservar mi cuenta",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        PieSeguridad(texto = "Te pediremos confirmar antes de borrar")
    }
}

@Composable
private fun FilaQueSeElimina(
    texto: String,
    icono: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(30.dp),
            shape = RoundedCornerShape(9.dp),
            color = NexoDangerSoft
        ) {
            Box(contentAlignment = Alignment.Center) { icono() }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = texto,
            color = NexoTextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ---------- Pantalla 3: Confirmar eliminación (Modal inferior) ----------

@Composable
private fun ConfirmarEliminacionOverlay(
    uiState: EliminarCuentaUiState,
    onTextoChange: (String) -> Unit,
    onCheckChange: (Boolean) -> Unit,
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
                .imePadding()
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
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFFCBD5E1))
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = NexoDangerSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoPapelera(color = NexoDanger, sizeDp = 24)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Confirmar eliminación",
                    color = NexoTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Para evitar borrados accidentales, confirma que deseas eliminar tu cuenta definitivamente.",
                    color = NexoTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Escribe ELIMINAR para confirmar",
                        color = NexoTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.textoConfirmacion,
                        onValueChange = onTextoChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.cargando,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "ELIMINAR",
                                color = NexoHint,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = NexoDanger,
                            unfocusedBorderColor = NexoBorder,
                            focusedTextColor = NexoTextPrimary,
                            unfocusedTextColor = NexoTextPrimary,
                            cursorColor = NexoDanger
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.cargando) {
                            onCheckChange(!uiState.entiendePermanencia)
                        },
                    verticalAlignment = Alignment.Top
                ) {
                    NexoDangerCheckbox(checked = uiState.entiendePermanencia)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Entiendo que esta acción es permanente y que se borrarán todos mis datos.",
                        color = NexoTextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }

                if (uiState.mensajeError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = NexoDangerSoft,
                        border = BorderStroke(1.dp, NexoDangerBorder)
                    ) {
                        Text(
                            text = uiState.mensajeError,
                            color = NexoDanger,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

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
                            fontSize = 14.sp,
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
                            disabledContainerColor = NexoDanger.copy(alpha = 0.55f)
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
                                text = "Eliminar cuenta",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun NexoDangerCheckbox(checked: Boolean) {
    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(18.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (checked) NexoDanger else Color.White)
            .border(
                width = 1.5.dp,
                color = if (checked) NexoDanger else NexoBorder,
                shape = RoundedCornerShape(5.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            IconoCheck(color = Color.White, sizeDp = 12)
        }
    }
}

// ---------- Pantalla 4: Cuenta eliminada ----------

@Composable
private fun CuentaEliminadaContent(
    onCrearCuentaNueva: () -> Unit,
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
            Surface(shape = RoundedCornerShape(50), color = NexoSurfaceTint) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoPapelera(color = NexoTextSecondary, sizeDp = 12)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Cuenta eliminada",
                        color = NexoTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(modifier = Modifier.size(134.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = NexoSuccessSoft, radius = size.minDimension * 0.44f)
                drawCircle(
                    color = Color(0xFFF59E0B),
                    radius = 4.dp.toPx(),
                    center = Offset(size.width * 0.14f, size.height * 0.24f)
                )
                drawCircle(
                    color = Color(0xFF7C3AED),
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
            text = "Cuenta eliminada",
            color = NexoTextPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tu cuenta y tus datos asociados se han\nborrado de Nexo.",
            color = NexoTextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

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
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(11.dp),
                    color = NexoSuccessSoft
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconoEscudoCheck(color = NexoSuccess, sizeDp = 18)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Eliminación completada",
                        color = NexoTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Tus datos ya no están en nuestros servidores.",
                        color = NexoTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = NexoSuccessSoft) {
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

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NexoSurfaceTint
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "¿Quieres volver algún día?",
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
                            IconoPersonaMas(color = NexoBlue, sizeDp = 15)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Podrás crear una cuenta nueva en Nexo cuando lo desees.",
                        color = NexoTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onCrearCuentaNueva,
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
                text = "Crear una cuenta nueva",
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
                text = "Ir al inicio de sesión",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        PieSeguridad(texto = "Sesión cerrada en este dispositivo")
    }
}

// ---------- Componentes reutilizables ----------

@Composable
private fun EtiquetaSeccion(texto: String, color: Color) {
    Text(
        text = texto,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.7.sp
    )
}

@Composable
private fun TarjetaGrupo(content: @Composable () -> Unit) {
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
    iconoBg: Color,
    icono: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = RoundedCornerShape(11.dp),
            color = iconoBg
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
            Surface(shape = RoundedCornerShape(50), color = NexoSuccessSoft) {
                Text(
                    text = badge,
                    color = NexoSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            IconoChevron(color = NexoHint)
        }
    }
}

@Composable
private fun NexoBottomBarPerfil(onIrAInicio: () -> Unit) {
    Surface(color = Color.White) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = NexoBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ItemNav("Inicio", false, Modifier.weight(1f), { IconoCasa(NexoTextSecondary) }, onIrAInicio)
                ItemNav("Rutas", false, Modifier.weight(1f), { IconoRuta(NexoTextSecondary) }) {}
                ItemNav("Lugares", false, Modifier.weight(1f), { IconoPin(NexoTextSecondary, 19) }) {}
                ItemNav("Perfil", true, Modifier.weight(1f), { IconoPersona(NexoBlue, 19) }) {}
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
private fun IconoLapiz(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.68f, h * 0.14f); lineTo(w * 0.86f, h * 0.32f); lineTo(w * 0.34f, h * 0.84f)
            lineTo(w * 0.14f, h * 0.88f); lineTo(w * 0.18f, h * 0.66f); close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoCampana(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = Path().apply {
            moveTo(w * 0.22f, h * 0.70f); lineTo(w * 0.28f, h * 0.40f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.14f, w * 0.72f, h * 0.40f)
            lineTo(w * 0.78f, h * 0.70f); close()
        }
        drawPath(p, color, style = st)
        drawLine(color, Offset(w * 0.42f, h * 0.84f), Offset(w * 0.58f, h * 0.84f), 1.7.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun IconoApariencia(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width; val h = size.height
        drawCircle(color, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(1.7.dp.toPx()))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.38f, h * 0.40f))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.62f, h * 0.40f))
        drawCircle(color, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.62f))
    }
}

@Composable
private fun IconoEscudoCheck(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.12f); lineTo(w * 0.84f, h * 0.26f); lineTo(w * 0.84f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.72f, w * 0.68f, h * 0.84f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.32f, h * 0.84f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.26f); close()
        }
        drawPath(p, color, style = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val c = Path().apply {
            moveTo(w * 0.36f, h * 0.50f); lineTo(w * 0.46f, h * 0.60f); lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(c, color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun IconoSalir(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val puerta = Path().apply {
            moveTo(w * 0.44f, h * 0.16f); lineTo(w * 0.18f, h * 0.16f)
            lineTo(w * 0.18f, h * 0.84f); lineTo(w * 0.44f, h * 0.84f)
        }
        drawPath(puerta, color, style = st)
        drawLine(color, Offset(w * 0.38f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), 1.7.dp.toPx(), StrokeCap.Round)
        val flecha = Path().apply {
            moveTo(w * 0.66f, h * 0.30f); lineTo(w * 0.86f, h * 0.50f); lineTo(w * 0.66f, h * 0.70f)
        }
        drawPath(flecha, color, style = st)
    }
}

@Composable
private fun IconoPapelera(color: Color, sizeDp: Int = 18) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.7.dp.toPx()
        val st = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(w * 0.16f, h * 0.26f), Offset(w * 0.84f, h * 0.26f), s, StrokeCap.Round)
        val asa = Path().apply {
            moveTo(w * 0.36f, h * 0.26f); lineTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f); lineTo(w * 0.64f, h * 0.26f)
        }
        drawPath(asa, color, style = st)
        val cubo = Path().apply {
            moveTo(w * 0.24f, h * 0.26f); lineTo(w * 0.30f, h * 0.86f)
            lineTo(w * 0.70f, h * 0.86f); lineTo(w * 0.76f, h * 0.26f)
        }
        drawPath(cubo, color, style = st)
        drawLine(color, Offset(w * 0.42f, h * 0.42f), Offset(w * 0.42f, h * 0.72f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.58f, h * 0.42f), Offset(w * 0.58f, h * 0.72f), s, StrokeCap.Round)
    }
}

@Composable
private fun IconoTrianguloAlerta(color: Color, sizeDp: Int = 20) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.8.dp.toPx()
        val tri = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.90f, h * 0.84f)
            lineTo(w * 0.10f, h * 0.84f)
            close()
        }
        drawPath(tri, color, style = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.50f, h * 0.38f), Offset(w * 0.50f, h * 0.60f), s, StrokeCap.Round)
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.72f))
    }
}

@Composable
private fun IconoChevron(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width; val h = size.height
        val p = Path().apply {
            moveTo(w * 0.36f, h * 0.22f); lineTo(w * 0.66f, h * 0.50f); lineTo(w * 0.36f, h * 0.78f)
        }
        drawPath(p, color, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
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
private fun IconoPersonaMas(color: Color, sizeDp: Int = 15) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val w = size.width; val h = size.height; val s = 1.6.dp.toPx()
        val st = Stroke(s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.32f), style = st)
        val hombros = Path().apply {
            moveTo(w * 0.10f, h * 0.84f)
            cubicTo(w * 0.10f, h * 0.60f, w * 0.66f, h * 0.60f, w * 0.66f, h * 0.84f)
        }
        drawPath(hombros, color, style = st)
        drawLine(color, Offset(w * 0.78f, h * 0.36f), Offset(w * 0.78f, h * 0.64f), s, StrokeCap.Round)
        drawLine(color, Offset(w * 0.64f, h * 0.50f), Offset(w * 0.92f, h * 0.50f), s, StrokeCap.Round)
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
private fun IconoAjustes(color: Color, sizeDp: Int = 15) {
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
private fun IconoCandadoPequeno(color: Color) {
    Canvas(modifier = Modifier.size(13.dp)) {
        val w = size.width; val h = size.height
        val st = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.60f, h * 0.42f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = st
        )
        val arco = Path().apply {
            moveTo(w * 0.34f, h * 0.46f); lineTo(w * 0.34f, h * 0.32f)
            cubicTo(w * 0.34f, h * 0.14f, w * 0.66f, h * 0.14f, w * 0.66f, h * 0.32f)
            lineTo(w * 0.66f, h * 0.46f)
        }
        drawPath(arco, color, style = st)
    }
}

// ---------- Previews (las 4 pantallas de HU-04) ----------

@Preview(showBackground = true, showSystemUi = true, name = "1. Cuenta y ajustes")
@Composable
private fun CuentaConZonaPeligroPreview() {
    CuentaConZonaPeligroContent(
        uiState = EliminarCuentaUiState(),
        onVolver = {}, onEditarPerfil = {}, onCerrarSesionClick = {},
        onEliminarCuentaClick = {}, onIrAInicio = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "2. Advertencia")
@Composable
private fun AdvertenciaPreview() {
    AdvertenciaEliminacionContent(
        uiState = EliminarCuentaUiState(),
        onVolver = {}, onContinuarClick = {}, onCancelarClick = {}
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "3. Confirmar eliminación")
@Composable
private fun ConfirmarEliminacionPreview() {
    Box(modifier = Modifier.fillMaxSize()) {
        AdvertenciaEliminacionContent(
            uiState = EliminarCuentaUiState(),
            onVolver = {}, onContinuarClick = {}, onCancelarClick = {}
        )
        ConfirmarEliminacionOverlay(
            uiState = EliminarCuentaUiState(
                paso = PasoEliminarCuenta.CONFIRMAR_ELIMINACION,
                textoConfirmacion = "ELIMINAR",
                entiendePermanencia = true
            ),
            onTextoChange = {}, onCheckChange = {}, onCancelar = {}, onConfirmar = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "4. Cuenta eliminada")
@Composable
private fun CuentaEliminadaPreview() {
    CuentaEliminadaContent(onCrearCuentaNueva = {}, onIrAIniciarSesion = {})
}