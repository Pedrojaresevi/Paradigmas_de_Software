package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseGeocodificadorRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarClicMapaScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarClicMapaViewModel
import com.example.paradigmasdesoftware.ui.login.LoginScreen
import com.example.paradigmasdesoftware.ui.login.LoginViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

/**
 * Pantallas navegadas por la app en esta iteración (HU11). La navegación real
 * (HU08 listado, HU16 rutas…) se sustituirá por Navigation Compose cuando sus
 * pantallas estén implementadas.
 */
private enum class Pantalla {
    /** Comprobando la sesión real de Firebase al arrancar. */
    COMPROBANDO,
    LOGIN,
    ALTA_POR_CLIC_MAPA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Punto de composición de la app: los repositorios reales (patrón
        // Adapter sobre Firebase/Mapbox) se construyen una sola vez y se
        // inyectan en el servicio (Facade), que es el que usan los
        // ViewModel (MVVM). Las firmas de los servicios no cambian, para
        // que it-01 e it-02 puedan integrar sus implementaciones.
        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val lugarInteresRepo = FirebaseLugarInteresRepo()
        val geocodificadorRepo = FirebaseGeocodificadorRepo()
        val lugarInteresServicio = LugarInteresServicio(lugarInteresRepo, autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                var pantalla by remember { mutableStateOf(Pantalla.COMPROBANDO) }

                // La sesión se consulta en el repositorio real al arrancar:
                // sin sesión no se entra en el flujo de lugares.
                LaunchedEffect(Unit) {
                    pantalla = try {
                        if (autenticacionRepo.haySesionActiva()) {
                            Pantalla.ALTA_POR_CLIC_MAPA
                        } else {
                            Pantalla.LOGIN
                        }
                    } catch (error: Exception) {
                        Pantalla.LOGIN
                    }
                }

                when (pantalla) {
                    Pantalla.COMPROBANDO -> CargandoSesion()

                    Pantalla.LOGIN -> {
                        val loginViewModel: LoginViewModel = viewModel(
                            factory = LoginViewModel.Factory(
                                autenticacionRepo = autenticacionRepo
                            )
                        )
                        LoginScreen(
                            viewModel = loginViewModel,
                            onExito = { pantalla = Pantalla.ALTA_POR_CLIC_MAPA }
                        )
                    }

                    Pantalla.ALTA_POR_CLIC_MAPA -> {
                        val altaViewModel: AltaLugarClicMapaViewModel = viewModel(
                            factory = AltaLugarClicMapaViewModel.Factory(
                                lugarInteresServicio = lugarInteresServicio,
                                autenticacionRepo = autenticacionRepo,
                                geocodificadorRepo = geocodificadorRepo
                            )
                        )
                        AltaLugarClicMapaScreen(
                            viewModel = altaViewModel,
                            onSalir = {
                                // Sin pantalla de listado todavía (HU08): se
                                // vuelve al login. «Añadir a una ruta» (HU16)
                                // y «Volver a lugares» (HU08) harán lo mismo
                                // cuando sus pantallas existan.
                                pantalla = Pantalla.LOGIN
                            },
                            onAnadirARuta = { pantalla = Pantalla.LOGIN },
                            onVolverALugares = { pantalla = Pantalla.LOGIN }
                        )
                    }
                }
            }
        }
    }
}

/** Indicador de carga mientras se comprueba la sesión real. */
@Composable
private fun CargandoSesion() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Azul)
    }
}
