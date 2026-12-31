package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import com.example.paradigmasdesoftware.ui.login.LoginScreen
import com.example.paradigmasdesoftware.ui.login.LoginViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo()
        val autenticacionServicio = AutenticacionServicio(autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.Factory(autenticacionServicio)
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginExitoso = {
                        // TODO: navegar a la pantalla principal cuando se integre la navegación en it-01
                    },
                    onIrARegistro = {
                        // TODO: navegar a HU-01 (Crear cuenta) cuando se integre en it-01
                    }
                )
            }
        }
    }
}