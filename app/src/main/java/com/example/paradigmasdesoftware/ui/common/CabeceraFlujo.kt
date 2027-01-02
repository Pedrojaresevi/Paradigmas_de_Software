package com.example.paradigmasdesoftware.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Cabecera común de los flujos de alta (formato Figma): botón volver a la
 * izquierda, acción con su contexto a la derecha ("Cancelar / Lugares",
 * "Creado / Lugar guardado"...), etiqueta del flujo con el paso y la barra
 * de progreso de 3 tramos.
 *
 * Si [paso] es null no se pinta ni el contador ni la barra (pantallas que no
 * son un flujo por pasos, como el listado de la HU08).
 */
@Composable
fun CabeceraFlujo(
    onVolver: () -> Unit,
    textoAccion: String,
    contextoAccion: String,
    etiqueta: String,
    paso: Int?,
    onAccion: (() -> Unit)?,
    totalPasos: Int = 3
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onVolver,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GrisClaro)
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = TextoPrimario,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            if (onAccion != null) {
                Text(
                    text = textoAccion,
                    color = Azul,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(text = contextoAccion, color = TextoSecundario, fontSize = 11.sp)
        }
    }

    Spacer(Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(
            text = etiqueta,
            color = TextoSecundario,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (paso != null) {
            Text(
                text = "Paso $paso de $totalPasos",
                color = Azul,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (paso != null) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(4.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            repeat(totalPasos) { indice ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (indice < paso) Azul else Borde)
                )
            }
        }
    }
}
