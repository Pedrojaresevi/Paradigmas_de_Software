package com.example.paradigmasdesoftware

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward

import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.FirebaseAutRepo
import com.example.paradigmasdesoftware.repositorio.FirebaseLugarInteresRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.AvisoAnimado
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.BotonPrimarioAnimado
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaLugarViewModel
import com.example.paradigmasdesoftware.ui.lugar.AltaToponimoScreen
import com.example.paradigmasdesoftware.ui.lugar.AltaToponimoViewModel
import com.example.paradigmasdesoftware.ui.lugar.EditarLugarScreen
import com.example.paradigmasdesoftware.ui.lugar.EditarLugarViewModel
import com.example.paradigmasdesoftware.ui.lugar.LugarDetalleScreen
import com.example.paradigmasdesoftware.ui.lugar.LugaresListaScreen
import com.example.paradigmasdesoftware.ui.lugar.LugaresListaViewModel
import com.example.paradigmasdesoftware.ui.login.LoginScreen
import com.example.paradigmasdesoftware.ui.login.LoginViewModel
import com.example.paradigmasdesoftware.ui.theme.ParadigmasDeSoftwareTheme

/** Pantallas del flujo actual (navegación mínima con HU08, HU09, HU10 integradas). */
private enum class Pantalla {
    /** Comprobando la sesión real de Firebase al arrancar. */
    COMPROBANDO,
    LOGIN,
    HOME,
    ALTA_COORDENADAS,
    ALTA_TOPONIMO,
    ELEGIR_METODO,
    LUGARES_LISTA,
    LUGAR_DETALLE,
    EDITAR_LUGAR,
    MARCAR_MAPA
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Punto de composición de la app: los repositorios reales (patrón
        // Adapter sobre Firebase) se construyen una sola vez y se inyectan en
        // el servicio (Facade), que es el que usan los ViewModel (MVVM).
        val autenticacionRepo = FirebaseAutRepo(applicationContext)
        val lugarInteresRepo = FirebaseLugarInteresRepo()
        val lugarInteresServicio = LugarInteresServicio(lugarInteresRepo, autenticacionRepo)

        setContent {
            ParadigmasDeSoftwareTheme {
                var pantalla by remember { mutableStateOf(Pantalla.COMPROBANDO) }

                // La sesión se consulta en el repositorio real al arrancar:
                // sin sesión no se entra en ningún flujo de lugares.
                LaunchedEffect(Unit) {
                    pantalla = try {
                        if (autenticacionRepo.haySesionActiva()) {
                            Pantalla.HOME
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
                            onExito = { pantalla = Pantalla.HOME }
                        )
                    }

                    Pantalla.HOME -> {
                        // La pantalla principal de lugares es el listado (HU08)
                        pantalla = Pantalla.LUGARES_LISTA
                    }

                    Pantalla.ELEGIR_METODO -> ElegirMetodoAlta(
                        onToponimo = { pantalla = Pantalla.ALTA_TOPONIMO },
                        onCoordenadas = { pantalla = Pantalla.ALTA_COORDENADAS },
                        onMapa = { pantalla = Pantalla.MARCAR_MAPA },
                        onCancelar = { pantalla = Pantalla.HOME }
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
                            onVolver = { pantalla = Pantalla.HOME }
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
                            onVolver = { pantalla = Pantalla.HOME }
                        )
                    }

                    Pantalla.LUGARES_LISTA -> {
                        val lugaresViewModel: LugaresListaViewModel = viewModel(
                            factory = LugaresListaViewModel.Factory(
                                lugarInteresServicio = lugarInteresServicio,
                                autenticacionRepo = autenticacionRepo
                            )
                        )
                        LugaresListaScreen(
                            viewModel = lugaresViewModel,
                            onNavegarAlta = { pantalla = Pantalla.ELEGIR_METODO },
                            onNavegarDetalle = { lugar ->
                                // Guardamos el lugar seleccionado y navegamos
                                // (en una app real usaríamos remember o ViewModel compartido)
                                pantalla = Pantalla.LUGAR_DETALLE
                            },
                            onEliminar = { lugar ->
                                // Llamar al servicio para eliminar
                                // TODO: integrar con ViewModel
                                println("Eliminar: ${lugar.nombre}")
                            },
                            onEditar = { lugar ->
                                // Navegar a pantalla de edición (HU-10)
                                pantalla = Pantalla.EDITAR_LUGAR
                            },
                            onVolver = { pantalla = Pantalla.HOME }
                        )
                    }

                    Pantalla.LUGAR_DETALLE -> {
                        // En implementación real el lugar vendría del ViewModel/argumento de navegación
                        // Aquí usamos un placeholder del último lugar creado o lista
                        LugarDetalleScreen(
                            lugar = com.example.paradigmasdesoftware.modelo.LugarInteres(
                                nombre = "Mirador de Valdehierro",
                                latitud = 40.7651,
                                longitud = -4.0564,
                                emailUsuario = "ana@uji.es",
                                descripcion = "Sierra de Guadarrama · Cima · 2.008 m"
                            ),
                            onVolver = { pantalla = Pantalla.LUGARES_LISTA },
                            onAnadirARuta = { /* TODO: navegar a HU18 */ }
                        )
                    }

                    Pantalla.EDITAR_LUGAR -> {
                        val editarViewModel: EditarLugarViewModel = viewModel(
                            factory = EditarLugarViewModel.Factory(
                                lugarInteresServicio = lugarInteresServicio,
                                autenticacionRepo = autenticacionRepo
                            )
                        )
                        // Inicializar el formulario con LaunchedEffect al componer
                        val lugarAEditar = com.example.paradigmasdesoftware.modelo.LugarInteres(
                            nombre = "Mirador de Valdehierro",
                            latitud = 40.7651,
                            longitud = -4.0564,
                            emailUsuario = "ana@uji.es",
                            descripcion = "Sierra de Guadarrama · Cima · 2.008 m"
                        )
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            editarViewModel.inicializar(lugarAEditar)
                        }
                        EditarLugarScreen(
                            viewModel = editarViewModel,
                            onVolver = { pantalla = Pantalla.LUGARES_LISTA }
                        )
                    }

                    Pantalla.MARCAR_MAPA -> {
                        // Placeholder para HU-11 (Marcar en el mapa)
                        MarcarMapaPlaceholder(onVolver = { pantalla = Pantalla.HOME })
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

/**
 * Entrada al flujo de lugares: botón para elegir el método de alta.
 */
@Composable
private fun EntradaLugares(onElegirMetodo: () -> Unit) {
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
            text = "Guarda puntos por coordenadas o topónimo y úsalos en tus rutas.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        Button(
            onClick = onElegirMetodo,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Azul,
                contentColor = Color.White
            )
        ) {
            Text(text = "Añadir nuevo lugar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Pantalla "Elegir método de alta" (frame 1 de Figma HU-07).
 */
@Composable
private fun ElegirMetodoAlta(
    onToponimo: () -> Unit,
    onCoordenadas: () -> Unit,
    onMapa: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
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

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "¿Cómo quieres añadirlo?", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Elige la forma más sencilla de localizar tu lugar de interés.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
            Spacer(Modifier.height(20.dp))

            TarjetaMetodo(
                icono = Icons.Filled.Search,
                titulo = "Buscar por topónimo",
                subtitulo = "Recomendado",
                descripcion = "Escribe el nombre del lugar y elige el resultado correcto.",
                seleccionado = true,
                onClick = onToponimo
            )
            Spacer(Modifier.height(12.dp))

            TarjetaMetodo(
                icono = Icons.Filled.GpsFixed,
                titulo = "Usar coordenadas",
                subtitulo = null,
                descripcion = "Introduce la latitud y longitud si ya las conoces.",
                seleccionado = false,
                onClick = onCoordenadas
            )
            Spacer(Modifier.height(12.dp))

            TarjetaMetodo(
                icono = Icons.Filled.Place,
                titulo = "Marcar en el mapa",
                subtitulo = null,
                descripcion = "Sitúa manualmente el punto exacto en el mapa.",
                seleccionado = false,
                onClick = onMapa
            )
            Spacer(Modifier.height(20.dp))

            AvisoInfo(
                titulo = "¿Qué es un topónimo?",
                cuerpo = "Es el nombre propio de un lugar geográfico, como una cima, un paraje o una fuente."
            )

            Spacer(Modifier.height(16.dp))
            BotonPrimario(
                texto = "Continuar con topónimo",
                icono = Icons.Filled.ArrowForward,
                onClick = onToponimo
            )
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.TextButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth().height(40.dp)) {
                Text(text = "Cancelar", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TarjetaMetodo(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    subtitulo: String?,
    descripcion: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .background(if (seleccionado) AzulClaro else Color.White)
            .border(
                width = if (seleccionado) 1.5.dp else 1.dp,
                color = if (seleccionado) Azul else androidx.compose.ui.graphics.Color(0xFFDDE3EA),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
            .fillMaxWidth(),
        contentAlignment = androidx.compose.ui.Alignment.CenterStart
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Box(
                modifier = androidx.compose.ui.Modifier
                    .size(44.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .background(if (seleccionado) Azul else androidx.compose.ui.graphics.Color(0xFFF0F4F8)),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = if (seleccionado) Color.White else TextoPrimario,
                    modifier = androidx.compose.ui.Modifier.size(21.dp)
                )
            }
            androidx.compose.foundation.layout.Column {
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Text(text = titulo, color = TextoPrimario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    if (subtitulo != null) {
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(999.dp))
                                .background(AzulClaro)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = subtitulo,
                                color = Azul,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.height(3.dp))
                Text(text = descripcion, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
            }
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color(0xFF98A2B3),
                modifier = androidx.compose.ui.Modifier.size(20.dp)
            )
        }
    }
}

/** Aviso informativo (fondo azul claro). */
@Composable
private fun AvisoInfo(titulo: String?, cuerpo: String) {
    androidx.compose.foundation.layout.Row(
        modifier = androidx.compose.ui.Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .background(AzulClaro)
            .padding(12.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
    ) {
        androidx.compose.material3.Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = Azul,
            modifier = androidx.compose.ui.Modifier.size(18.dp)
        )
        androidx.compose.foundation.layout.Column {
            if (titulo != null) {
                Text(text = titulo, color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                androidx.compose.foundation.layout.Spacer(Modifier.height(3.dp))
            }
            Text(text = cuerpo, color = TextoSecundario, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

/** Placeholder para HU-11: Marcar en el mapa (próximamente). */
@Composable
private fun MarcarMapaPlaceholder(onVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = "Cancelar",
            contextoAccion = "Lugares",
            etiqueta = "MARCAR EN MAPA",
            paso = null,
            onAccion = onVolver
        )
        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            Icon(
                imageVector = Icons.Filled.Map,
                contentDescription = null,
                tint = Azul,
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(text = "Marcar en el mapa", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Esta funcionalidad estará disponible próximamente.\nPermitirá situar manualmente el punto exacto en el mapa.",
                color = TextoSecundario,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            AvisoAnimado(
                color = AzulClaro,
                icono = Icons.Filled.Info,
                tinteIcono = Azul,
                titulo = "Próximamente (HU-11)",
                cuerpo = "La funcionalidad de marcar en el mapa se implementará en una futura iteración."
            )
            Spacer(Modifier.height(24.dp))
            BotonPrimarioAnimado(
                texto = "Volver a elegir método",
                icono = Icons.Filled.ArrowBack,
                onClick = onVolver
            )
        }
    }
}
