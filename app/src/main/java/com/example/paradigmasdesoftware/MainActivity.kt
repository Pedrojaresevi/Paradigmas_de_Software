package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseCuentaRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseVehiculoRepo
import com.example.paradigmasdesoftware.servicio.CuentaServicio
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaScreen
import com.example.paradigmasdesoftware.ui.cuenta.EliminarCuentaViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val cuentaRepo = FirebaseCuentaRepo(applicationContext)
        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val vehiculoRepo = FirebaseVehiculoRepo(applicationContext)
        val cuentaServicio = CuentaServicio(cuentaRepo, autenticacionRepo, vehiculoRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                val eliminarCuentaViewModel: EliminarCuentaViewModel = viewModel(
                    factory = EliminarCuentaViewModel.Factory(cuentaServicio)
                )
                EliminarCuentaScreen(
                    viewModel = eliminarCuentaViewModel,
                    onIrARegistro = {
                        // TODO: navegar a HU-01 (Crear cuenta) al integrar en it-01
                    },
                    onIrAIniciarSesion = {
                        // TODO: navegar a HU-02 (Iniciar sesión) al integrar en it-01
                    },
                    onCerrarSesionClick = {
                        // TODO: navegar a HU-03 (Cerrar sesión) al integrar en it-01
                    }
                )
            }
        }
    }
}