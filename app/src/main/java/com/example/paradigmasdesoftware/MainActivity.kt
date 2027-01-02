package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseCuentaRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseVehiculoRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import com.example.paradigmasdesoftware.servicio.CuentaServicio
import com.example.paradigmasdesoftware.ui.autenticacion.RegistroScreen
import com.example.paradigmasdesoftware.ui.autenticacion.RegistroViewModel
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaScreen
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme
import com.google.firebase.auth.FirebaseAuth

private enum class PantallaApp {
    REGISTRO,
    CUENTA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val cuentaRepo = FirebaseCuentaRepo(applicationContext)
        val vehiculoRepo = FirebaseVehiculoRepo(applicationContext)

        val autenticacionServicio = AutenticacionServicio(autenticacionRepo)
        val cuentaServicio = CuentaServicio(cuentaRepo, autenticacionRepo, vehiculoRepo)

        val pantallaInicial = if (FirebaseAuth.getInstance().currentUser != null) {
            PantallaApp.CUENTA
        } else {
            PantallaApp.REGISTRO
        }

        setContent {
            ParadigmasDeSoftwareTheme {
                var pantallaActual by remember { mutableStateOf(pantallaInicial) }

                when (pantallaActual) {
                    PantallaApp.REGISTRO -> {
                        val registroViewModel: RegistroViewModel = viewModel(
                            factory = RegistroViewModel.Factory(autenticacionServicio)
                        )
                        RegistroScreen(
                            viewModel = registroViewModel,
                            onIrAIniciarSesion = {
                                // TODO: navegar a HU-02 (Iniciar sesión) al implementarla en it1
                            },
                            onContinuarTrasRegistro = {
                                pantallaActual = PantallaApp.CUENTA
                            }
                        )
                    }

                    PantallaApp.CUENTA -> {
                        val eliminarCuentaViewModel: EliminarCuentaViewModel = viewModel(
                            factory = EliminarCuentaViewModel.Factory(cuentaServicio)
                        )
                        EliminarCuentaScreen(
                            viewModel = eliminarCuentaViewModel,
                            onIrARegistro = {
                                pantallaActual = PantallaApp.REGISTRO
                            },
                            onIrAIniciarSesion = {
                                // TODO: navegar a HU-02 (Iniciar sesión) al implementarla en it1
                            },
                            onCerrarSesionClick = {
                                // TODO: navegar a HU-03 (Cerrar sesión) al implementarla en it1
                            }
                        )
                    }
                }
            }
        }
    }
}