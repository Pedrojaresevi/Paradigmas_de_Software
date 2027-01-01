package com.example.paradigmasdesoftware

import android.content.Intent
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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo()
        val autenticacionServicio = AutenticacionServicio(autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModel.Factory(
                        autenticacionServicio = autenticacionServicio,
                        onEnviarRecuperacion = { correo ->
                            FirebaseAuth.getInstance().sendPasswordResetEmail(correo).await()
                        }
                    )
                )
                LoginScreen(
                    viewModel = loginViewModel,
                    onAbrirCorreo = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_EMAIL)
                            startActivity(intent)
                        }
                    },
                    onIrARegistro = {
                        // TODO: navegar a HU-01 al integrar en it-01
                    },
                    onIrAPerfil = {
                        // TODO: navegar a HU-03 al integrar en it-01
                    }
                )
            }
        }
    }
}