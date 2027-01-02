package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import com.example.paradigmasdesoftware.ui.common.AvisoAnimado
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.BotonPrimarioAnimado
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.TarjetaMetodo
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import com.example.paradigmasdesoftware.ui.login.LoginScreen
import com.example.paradigmasdesoftware.ui.login.LoginViewModel
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarViewModel
import com.example.paradigmasdesoftware.ui.lugar.AltaToponimoScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaToponimoViewModel
import com.example.paradigmasdesoftware.ui.lugar.EditarLugarScreen
import com.example.paradigmasdesoftware.ui.lugar.EditarLugarViewModel
import com.example.paradigmasdesoftware.ui.lugar.LugarDetalleScreen
import com.example.paradigmasdesoftware.ui.lugar.LugaresListaScreen
import com.example.paradigmasdesoftware.ui.lugar.LugaresListaViewModel
import com.example.paradigmasdesoftware.ui.lugar.VistaPreviaEliminacionScreen
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

/** Pantallas del flujo actual (navegación con HU-06, HU-07, HU-08, HU-09 y HU-10). */
private enum class Pantalla {
    COMPROBANDO,
    LOGIN,
    LUGARES_LISTA,
    ELEGIR_METODO,
    ALTA_COORDENADAS,
    ALTA_TOPONIMO,
    LUGAR_DETALLE,
    ELIMINAR_PREVIA,
    EDITAR_LUGAR,
    MARCAR_MAPA
}

private enum class MetodoAlta(val etiquetaBoton: String) {
    TOPONIMO("Continuar con topónimo"),
    COORDENADAS("Continuar con coordenadas"),
    MAPA("Continuar con mapa")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val lugarInteresRepo = FirebaseLugarInteresRepo(applicationContext)
        val lugarInteresServicio = LugarInteresServicio(lugarInteresRepo, autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                var pantalla by remember { mutableStateOf(Pantalla.COMPROBANDO) }
                var lugarSeleccionado by remember { mutableStateOf<LugarInteres?>(null) }
                var pantallaOrigenEliminacion by remember { mutableStateOf(Pantalla.LUGARES_LISTA) }

                val lugaresViewModel: LugaresListaViewModel = viewModel(
                    factory = LugaresListaViewModel.Factory(
                        lugarInteresServicio = lugarInteresServicio,
                        autenticacionRepo = autenticacionRepo
                    )
                )

                LaunchedEffect(Unit) {
                    pantalla = try {
                        if (autenticacionRepo.haySesionActiva()) {
                            Pantalla.LUGARES_LISTA
                        } else {
                            Pantalla.LOGIN
                        }
                    } catch (error: Exception) {
                        Pantalla.LOGIN
                    }
                }

                AnimatedContent(
                    targetState = pantalla,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 8 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 8 })
                    },
                    label = "navegacion_principal"
                ) { pantallaActual ->
                    when (pantallaActual) {
                        Pantalla.COMPROBANDO -> CargandoSesion()

                        Pantalla.LOGIN -> {
                            val loginViewModel: LoginViewModel = viewModel(
                                factory = LoginViewModel.Factory(
                                    autenticacionRepo = autenticacionRepo
                                )
                            )
                            LoginScreen(
                                viewModel = loginViewModel,
                                onExito = { pantalla = Pantalla.LUGARES_LISTA }
                            )
                        }

                        Pantalla.LUGARES_LISTA -> {
                            LugaresListaScreen(
                                viewModel = lugaresViewModel,
                                onNavegarAlta = { pantalla = Pantalla.ELEGIR_METODO },
                                onNavegarDetalle = { lugar ->
                                    lugarSeleccionado = lugar
                                    pantalla = Pantalla.LUGAR_DETALLE
                                },
                                onEliminar = { lugar ->
                                    lugarSeleccionado = lugar
                                    pantallaOrigenEliminacion = Pantalla.LUGARES_LISTA
                                    pantalla = Pantalla.ELIMINAR_PREVIA
                                },
                                onEditar = { lugar ->
                                    lugarSeleccionado = lugar
                                    pantalla = Pantalla.EDITAR_LUGAR
                                },
                                onVolver = { pantalla = Pantalla.LUGARES_LISTA }
                            )
                        }

                        Pantalla.ELEGIR_METODO -> ElegirMetodoAlta(
                            onToponimo = { pantalla = Pantalla.ALTA_TOPONIMO },
                            onCoordenadas = { pantalla = Pantalla.ALTA_COORDENADAS },
                            onMapa = { pantalla = Pantalla.MARCAR_MAPA },
                            onCancelar = { pantalla = Pantalla.LUGARES_LISTA }
                        )

                        Pantalla.ALTA_COORDENADAS -> {
                            val altaViewModel: AltaLugarViewModel = viewModel(
                                factory = AltaLugarViewModel.Factory(
                                    lugarInteresServicio = lugarInteresServicio,
                                    autenticacionRepo = autenticacionRepo
                                )
                            )
                            AltaLugarScreen(
                                viewModel = altaViewModel,
                                onVolver = { pantalla = Pantalla.LUGARES_LISTA }
                            )
                        }

                        Pantalla.ALTA_TOPONIMO -> {
                            val altaToponimoViewModel: AltaToponimoViewModel = viewModel(
                                factory = AltaToponimoViewModel.Factory(
                                    lugarInteresServicio = lugarInteresServicio,
                                    autenticacionRepo = autenticacionRepo,
                                    geocodificadorRepo = lugarInteresServicio.geocodificadorRepo
                                )
                            )
                            AltaToponimoScreen(
                                viewModel = altaToponimoViewModel,
                                onVolver = { pantalla = Pantalla.LUGARES_LISTA }
                            )
                        }

                        Pantalla.LUGAR_DETALLE -> {
                            val lugar = lugarSeleccionado
                            if (lugar == null) {
                                LaunchedEffect(Unit) { pantalla = Pantalla.LUGARES_LISTA }
                            } else {
                                LugarDetalleScreen(
                                    lugar = lugar,
                                    onVolver = { pantalla = Pantalla.LUGARES_LISTA },
                                    onAnadirARuta = { /* TODO: navegar a HU18 */ },
                                    onEditar = { pantalla = Pantalla.EDITAR_LUGAR },
                                    onEliminar = {
                                        pantallaOrigenEliminacion = Pantalla.LUGAR_DETALLE
                                        pantalla = Pantalla.ELIMINAR_PREVIA
                                    }
                                )
                            }
                        }

                        Pantalla.ELIMINAR_PREVIA -> {
                            val lugar = lugarSeleccionado
                            if (lugar == null) {
                                LaunchedEffect(Unit) { pantalla = Pantalla.LUGARES_LISTA }
                            } else {
                                VistaPreviaEliminacionScreen(
                                    lugar = lugar,
                                    onVolver = { pantalla = pantallaOrigenEliminacion },
                                    onConfirmarEliminacion = {
                                        lugaresViewModel.eliminarLugar(lugar) {
                                            lugarSeleccionado = null
                                            pantalla = Pantalla.LUGARES_LISTA
                                        }
                                    }
                                )
                            }
                        }

                        Pantalla.EDITAR_LUGAR -> {
                            val lugar = lugarSeleccionado
                            if (lugar == null) {
                                LaunchedEffect(Unit) { pantalla = Pantalla.LUGARES_LISTA }
                            } else {
                                val editarViewModel: EditarLugarViewModel = viewModel(
                                    factory = EditarLugarViewModel.Factory(
                                        lugarInteresServicio = lugarInteresServicio,
                                        autenticacionRepo = autenticacionRepo
                                    )
                                )
                                LaunchedEffect(lugar) {
                                    editarViewModel.inicializar(lugar)
                                }
                                EditarLugarScreen(
                                    viewModel = editarViewModel,
                                    onVolver = { pantalla = Pantalla.LUGARES_LISTA }
                                )
                            }
                        }

                        Pantalla.MARCAR_MAPA -> {
                            MarcarMapaPlaceholder(
                                onVolver = { pantalla = Pantalla.ELEGIR_METODO },
                                onCancelar = { pantalla = Pantalla.LUGARES_LISTA }
                            )
                        }
                    }
                }
            }
        }
    }
}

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

/**
 * Pantalla "Elegir método de alta" (Figma HU-07 2:1121).
 * Permite seleccionar interactivamente cualquiera de las 3 opciones y
 * actualiza el botón principal en consecuencia.
 */
@Composable
private fun ElegirMetodoAlta(
    onToponimo: () -> Unit,
    onCoordenadas: () -> Unit,
    onMapa: () -> Unit,
    onCancelar: () -> Unit
) {
    var metodoSeleccionado by remember { mutableStateOf(MetodoAlta.TOPONIMO) }

    fun continuarCon(metodo: MetodoAlta) {
        when (metodo) {
            MetodoAlta.TOPONIMO -> onToponimo()
            MetodoAlta.COORDENADAS -> onCoordenadas()
            MetodoAlta.MAPA -> onMapa()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onCancelar,
            textoAccion = "Cancelar",
            contextoAccion = "Lugares",
            etiqueta = "NUEVO LUGAR",
            paso = 1,
            onAccion = onCancelar
        )
        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "¿Cómo quieres añadirlo?",
                color = TextoPrimario,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Elige la forma más sencilla de localizar tu lugar de interés.",
                color = TextoSecundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(18.dp))

            TarjetaMetodo(
                icono = Icons.Filled.Search,
                titulo = "Buscar por topónimo",
                subtitulo = "Recomendado",
                descripcion = "Escribe el nombre del lugar y elige el resultado correcto.",
                seleccionado = metodoSeleccionado == MetodoAlta.TOPONIMO,
                onClick = { metodoSeleccionado = MetodoAlta.TOPONIMO }
            )
            Spacer(Modifier.height(10.dp))

            TarjetaMetodo(
                icono = Icons.Filled.GpsFixed,
                titulo = "Usar coordenadas",
                subtitulo = null,
                descripcion = "Introduce la latitud y longitud si ya las conoces.",
                seleccionado = metodoSeleccionado == MetodoAlta.COORDENADAS,
                onClick = { metodoSeleccionado = MetodoAlta.COORDENADAS }
            )
            Spacer(Modifier.height(10.dp))

            TarjetaMetodo(
                icono = Icons.Filled.Place,
                titulo = "Marcar en el mapa",
                subtitulo = null,
                descripcion = "Sitúa manualmente el punto exacto en el mapa.",
                seleccionado = metodoSeleccionado == MetodoAlta.MAPA,
                onClick = { metodoSeleccionado = MetodoAlta.MAPA }
            )
            Spacer(Modifier.height(16.dp))

            AvisoAnimado(
                color = AzulClaro,
                icono = Icons.Filled.Info,
                tinteIcono = Azul,
                titulo = "¿Qué es un topónimo?",
                cuerpo = "Es el nombre propio de un lugar geográfico, como una cima, un paraje o una fuente."
            )
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimarioAnimado(
                texto = metodoSeleccionado.etiquetaBoton,
                icono = Icons.Filled.ArrowForward,
                onClick = { continuarCon(metodoSeleccionado) }
            )
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = onCancelar,
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = "Cancelar",
                    color = TextoSecundario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/** Placeholder para HU-11: Marcar en el mapa (próximamente). */
@Composable
private fun MarcarMapaPlaceholder(
    onVolver: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Lugares",
            etiqueta = "MARCAR EN MAPA",
            paso = null,
            onAccion = onCancelar
        )
        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))
            Icon(
                imageVector = Icons.Filled.Map,
                contentDescription = null,
                tint = Azul,
                modifier = Modifier.size(60.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Marcar en el mapa",
                color = TextoPrimario,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Esta funcionalidad estará disponible próximamente.\nPermitirá situar manualmente el punto exacto en el mapa.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            AvisoAnimado(
                color = AzulClaro,
                icono = Icons.Filled.Info,
                tinteIcono = Azul,
                titulo = "Próximamente (HU-11)",
                cuerpo = "La funcionalidad de marcar en el mapa se implementará en una futura iteración."
            )
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimarioAnimado(
                texto = "Volver a elegir método",
                icono = Icons.Filled.ArrowBack,
                onClick = onVolver
            )
        }
    }
}
