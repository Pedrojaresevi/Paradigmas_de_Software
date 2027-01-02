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
import com.example.paradigmasdesoftware.ui.autenticacion.LoginScreen
import com.example.paradigmasdesoftware.ui.autenticacion.LoginViewModel
import com.example.paradigmasdesoftware.ui.autenticacion.RegistroScreen
import com.example.paradigmasdesoftware.ui.autenticacion.RegistroViewModel
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaScreen
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaViewModel
import com.example.paradigmasdesoftware.ui.perfil.PerfilScreen
import com.example.paradigmasdesoftware.ui.perfil.PerfilViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme
import com.google.firebase.auth.FirebaseAuth

private enum class PantallaApp {
    LOGIN,
    REGISTRO,
    CUENTA,
    PERFIL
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
            PantallaApp.LOGIN
        }

        setContent {
            ParadigmasDeSoftwareTheme {
                var pantallaActual by remember { mutableStateOf(pantallaInicial) }
                val uidActual = FirebaseAuth.getInstance().currentUser?.uid ?: "sin_sesion"

                when (pantallaActual) {
                    PantallaApp.LOGIN -> {
                        val loginViewModel: LoginViewModel = viewModel(
                            factory = LoginViewModel.Factory(autenticacionServicio)
                        )
                        LoginScreen(
                            viewModel = loginViewModel,
                            onSesionIniciada = { pantallaActual = PantallaApp.CUENTA },
                            onIrARegistro = { pantallaActual = PantallaApp.REGISTRO }
                        )
                    }

                    PantallaApp.REGISTRO -> {
                        val registroViewModel: RegistroViewModel = viewModel(
                            factory = RegistroViewModel.Factory(autenticacionServicio)
                        )
                        RegistroScreen(
                            viewModel = registroViewModel,
                            onIrAIniciarSesion = { pantallaActual = PantallaApp.LOGIN },
                            onContinuarTrasRegistro = { pantallaActual = PantallaApp.CUENTA }
                        )
                    }

                    PantallaApp.CUENTA -> {
                        val eliminarCuentaViewModel: EliminarCuentaViewModel = viewModel(
                            key = "cuenta_$uidActual",
                            factory = EliminarCuentaViewModel.Factory(cuentaServicio)
                        )
                        EliminarCuentaScreen(
                            viewModel = eliminarCuentaViewModel,
                            onIrARegistro = { pantallaActual = PantallaApp.REGISTRO },
                            onIrAIniciarSesion = { pantallaActual = PantallaApp.LOGIN },
                            onCerrarSesionClick = { pantallaActual = PantallaApp.PERFIL }
                        )
                    }

                    PantallaApp.PERFIL -> {
                        val perfilViewModel: PerfilViewModel = viewModel(
                            key = "perfil_$uidActual",
                            factory = PerfilViewModel.Factory(autenticacionServicio)
                        )
                        PerfilScreen(
                            viewModel = perfilViewModel,
                            onVolver = { pantallaActual = PantallaApp.CUENTA },
                            onIrAIniciarSesion = { pantallaActual = PantallaApp.LOGIN },
                            onIrARegistro = { pantallaActual = PantallaApp.REGISTRO },
                            onSesionExpirada = { pantallaActual = PantallaApp.LOGIN },
                            onIrAInicio = { pantallaActual = PantallaApp.CUENTA }
                        )
                    }
                }
            }
        }
    }
}