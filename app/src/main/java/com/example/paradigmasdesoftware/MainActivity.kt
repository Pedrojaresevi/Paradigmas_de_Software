package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.servicio.AutenticacionServicio
import com.example.paradigmasdesoftware.ui.perfil.PerfilScreen
import com.example.paradigmasdesoftware.ui.perfil.PerfilViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val autenticacionServicio = AutenticacionServicio(autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                val perfilViewModel: PerfilViewModel = viewModel(
                    factory = PerfilViewModel.Factory(autenticacionServicio)
                )
                PerfilScreen(
                    viewModel = perfilViewModel,
                    onIrAIniciarSesion = {
                        // TODO: navegar a HU-02 (Iniciar sesión) cuando se integre la navegación en it-01
                    },
                    onIrARegistro = {
                        // TODO: navegar a HU-01 (Crear cuenta) cuando se integre en it-01
                    },
                    onSesionExpirada = {
                        // TODO: redirigir a HU-02 (Iniciar sesión) al integrarse en it-01
                    }
                )
            }
        }
    }
}