package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import com.example.paradigmasdesoftware.ui.registro.RegistroScreen
import com.example.paradigmasdesoftware.ui.registro.RegistroViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val autenticacionServicio = AutenticacionServicio(autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                val registroViewModel: RegistroViewModel = viewModel(
                    factory = RegistroViewModel.Factory(autenticacionServicio)
                )
                RegistroScreen(
                    viewModel = registroViewModel,
                    onRegistroExitoso = {
                        // TODO: navegar a la pantalla principal cuando se integre la navegación en it-01
                    },
                    onIrAIniciarSesion = {
                        // TODO: navegar a HU-02 (Iniciar sesión) cuando se integre en it-01
                    }
                )
            }
        }
    }
}