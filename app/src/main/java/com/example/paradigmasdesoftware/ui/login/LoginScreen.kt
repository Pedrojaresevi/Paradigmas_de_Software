package com.example.paradigmasdesoftware.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.ui.common.AvisoAviso
import com.example.paradigmasdesoftware.ui.common.AvisoInfo
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CampoTexto
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario

/**
 * Pantalla de inicio de sesión.
 *
 * No pertenece a un HU concreto de la fase verde: es la entrada mínima que
 * hace demoable el flujo completo (las HU06-HU08 exigen sesión activa) hasta
 * que la iteración 1 sincronice su propio flujo de autenticación. Sigue el
 * mismo formato visual que el resto de pantallas de Figma.
 *
 * Patrón MVVM: dibuja [LoginUiState] y envía eventos a [LoginViewModel].
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onExito: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()

    LaunchedEffect(estado.sesionIniciada) {
        if (estado.sesionIniciada) onExito()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        // Marca del producto (formato del frame "Detalle" de Figma)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Azul),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(Modifier.size(8.dp))
            Text(text = "Tapemura", color = TextoPrimario, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(28.dp))
        Text(text = "Iniciar sesión", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Accede para guardar tus lugares de interés y usarlos en tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(20.dp))

        CampoTexto(
            etiqueta = "Email",
            obligatorio = true,
            valor = estado.email,
            onCambio = viewModel::onEmailChange,
            error = estado.errorEmail,
            placeholder = "tucorreo@ejemplo.com",
            icono = Icons.Filled.Email,
            teclado = KeyboardType.Email,
            accionTeclado = ImeAction.Next
        )
        Spacer(Modifier.height(11.dp))
        CampoTexto(
            etiqueta = "Contraseña",
            obligatorio = true,
            valor = estado.contraseña,
            onCambio = viewModel::onContraseñaChange,
            error = estado.errorContraseña,
            placeholder = "Mínimo 6 caracteres",
            icono = Icons.Filled.Lock,
            password = true,
            teclado = KeyboardType.Password,
            accionTeclado = ImeAction.Done
        )
        Spacer(Modifier.height(12.dp))

        AvisoInfo(
            titulo = null,
            cuerpo = "¿Primera vez en Tapemura? Crea una cuenta con tu email y una contraseña para empezar."
        )

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAviso(titulo = null, cuerpo = estado.mensajeError!!)
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimario(
            texto = if (estado.cargando) "Comprobando…" else "Iniciar sesión",
            onClick = viewModel::iniciarSesion,
            icono = Icons.Filled.ArrowForward,
            habilitado = !estado.cargando
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = viewModel::crearCuenta,
            modifier = Modifier.fillMaxWidth().height(40.dp),
            enabled = !estado.cargando
        ) {
            Text(
                text = "Crear cuenta",
                color = TextoSecundario,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
