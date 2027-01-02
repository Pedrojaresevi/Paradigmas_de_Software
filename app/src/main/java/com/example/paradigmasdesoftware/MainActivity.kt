package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Punto de composición de la app: los repositorios reales (patrón
        // Adapter sobre Firebase) se construyen una sola vez y se inyectan en
        // el servicio (Facade), que es el que usa el ViewModel (MVVM).
        val autenticacionRepo = FirebaseAutRepo()
        val lugarInteresRepo = FirebaseLugarInteresRepo()
        val lugarInteresServicio = LugarInteresServicio(lugarInteresRepo, autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                // Estado mínimo de navegación hasta que se integre la
                // navegación completa de la it-02 (HU08 listado, HU18 rutas...).
                var mostrarAlta by remember { mutableStateOf(false) }

                if (mostrarAlta) {
                    val altaViewModel: AltaLugarViewModel = viewModel(
                        factory = AltaLugarViewModel.Factory(
                            lugarInteresServicio = lugarInteresServicio,
                            autenticacionRepo = autenticacionRepo
                        )
                    )
                    AltaLugarScreen(
                        viewModel = altaViewModel,
                        onVolver = { mostrarAlta = false }
                    )
                } else {
                    EntradaLugares(onAltaLugar = { mostrarAlta = true })
                }
            }
        }
    }
}

/**
 * Entrada provisional al flujo de la HU06: solo el botón que abre el alta.
 * El listado completo de lugares de interés es la HU08, todavía sin implementar.
 */
@Composable
private fun EntradaLugares(onAltaLugar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Lugares de interés",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Guarda puntos por coordenadas y úsalos al crear tus rutas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        Button(
            onClick = onAltaLugar,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF356AE6),
                contentColor = Color.White
            )
        ) {
            Text(text = "Añadir nuevo lugar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
