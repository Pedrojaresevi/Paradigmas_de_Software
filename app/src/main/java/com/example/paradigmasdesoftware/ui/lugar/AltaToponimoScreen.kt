package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.AvisoAviso
import com.example.paradigmasdesoftware.ui.common.AvisoExito
import com.example.paradigmasdesoftware.ui.common.AvisoInfo
import com.example.paradigmasdesoftware.ui.common.BotonPrimario
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.CampoTexto
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.FondoMapa
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.MapaEstatico
import com.example.paradigmasdesoftware.ui.common.Navy
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario
import com.example.paradigmasdesoftware.ui.common.TarjetaFicha
import com.example.paradigmasdesoftware.ui.common.TarjetaDatosGuardados
import com.example.paradigmasdesoftware.ui.common.TarjetaResultado
import com.example.paradigmasdesoftware.ui.common.ChipConsulta
import com.example.paradigmasdesoftware.ui.common.SelectorExpandible
import com.example.paradigmasdesoftware.ui.common.AvisoAnimado
import com.example.paradigmasdesoftware.ui.common.BotonPrimarioAnimado
import com.example.paradigmasdesoftware.ui.common.AvisoExito
import com.example.paradigmasdesoftware.ui.common.TarjetaDatosGuardados
import com.example.paradigmasdesoftware.repositorio.GeocodificadorRepo
import kotlinx.coroutines.launch

// ============================================================================
// TOKENS DE COLOR
// ============================================================================

private val Borde = Color(0xFFDDE3EA)
private val BordeSecundario = Color(0xFFC9D2DE)
private val Placeholder = Color(0xFF98A2B3)
private val AvisoFondo = Color(0xFFFFF8E6)
private val AvisoIcono = Color(0xFFB7791F)
private val ChipFondo = Color(0xFFF0F4F8)

/**
 * Pantalla de alta de un lugar de interés por TOPÓNIMO (HU07).
 *
 * Patrón MVVM: este composable solo dibuja [AltaToponimoUiState] y envía
 * eventos a [AltaToponimoViewModel]; no contiene reglas de negocio.
 * Reproduce los 5 frames del diseño de Figma con UX mejorada:
 *   1. Elegir método de alta (topónimo/coordenadas/mapa)
 *   2. Buscar por topónimo (formulario con scroll y dropdowns)
 *   3. Resultados de topónimos (alternativas con mapa interactivo)
 *   4. Confirmar topónimo en mapa (previsualización)
 *   5. Detalle del lugar creado (éxito)
 */
@Composable
fun AltaToponimoScreen(
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val estado by viewModel.uiState.collectAsState()
    val pasoActual = when (estado.paso) {
        PasoAltaToponimo.FORMULARIO -> 1
        PasoAltaToponimo.RESULTADOS -> 2
        PasoAltaToponimo.PREVISUALIZACION -> 2
        PasoAltaToponimo.EXITO -> 3
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = onVolver,
            textoAccion = when (estado.paso) {
                PasoAltaToponimo.FORMULARIO -> "Cancelar"
                PasoAltaToponimo.RESULTADOS -> "Cancelar"
                PasoAltaToponimo.PREVISUALIZACION -> "Cancelar"
                PasoAltaToponimo.EXITO -> "Tapemura"
            },
            contextoAccion = when (estado.paso) {
                PasoAltaToponimo.FORMULARIO -> "Lugares"
                PasoAltaToponimo.RESULTADOS -> "Búsqueda"
                PasoAltaToponimo.PREVISUALIZACION -> "Confirmación"
                PasoAltaToponimo.EXITO -> "Creado"
            },
            etiqueta = "ALTA POR TOPÓNIMO",
            paso = pasoActual,
            onAccion = onVolver
        )
        Spacer(Modifier.height(12.dp))

        AnimatedVisibility(
            visible = (estado.paso == PasoAltaToponimo.FORMULARIO),
            enter = androidx.compose.animation.fadeIn(animationSpec = tween(250)) + androidx.compose.animation.slideInVertically(
                initialOffsetY = { 20 },
                animationSpec = tween(250)
            ),
            exit = androidx.compose.animation.fadeOut(animationSpec = tween(200)) + androidx.compose.animation.slideOutVertically(
                targetOffsetY = { -20 },
                animationSpec = tween(200)
            )
        ) {
            FormularioBusqueda(estado, viewModel, onVolver)
        }

        AnimatedVisibility(
            visible = (estado.paso == PasoAltaToponimo.RESULTADOS),
            enter = androidx.compose.animation.fadeIn(animationSpec = tween(250)) + androidx.compose.animation.slideInHorizontally(
                initialOffsetX = { 50 },
                animationSpec = tween(250)
            ),
            exit = androidx.compose.animation.fadeOut(animationSpec = tween(200)) + androidx.compose.animation.slideOutHorizontally(
                targetOffsetX = { -50 },
                animationSpec = tween(200)
            )
        ) {
            ResultadosToponimo(estado, viewModel)
        }

        AnimatedVisibility(
            visible = (estado.paso == PasoAltaToponimo.PREVISUALIZACION),
            enter = androidx.compose.animation.fadeIn(animationSpec = tween(250)) + androidx.compose.animation.slideInVertically(
                initialOffsetY = { 20 },
                animationSpec = tween(250)
            ),
            exit = androidx.compose.animation.fadeOut(animationSpec = tween(200)) + androidx.compose.animation.slideOutVertically(
                targetOffsetY = { -20 },
                animationSpec = tween(200)
            )
        ) {
            PrevisualizacionToponimo(estado, viewModel)
        }

        AnimatedVisibility(
            visible = (estado.paso == PasoAltaToponimo.EXITO),
            enter = androidx.compose.animation.fadeIn(animationSpec = tween(300)) + androidx.compose.animation.slideInVertically(
                initialOffsetY = { 50 },
                animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f)
            ),
            exit = androidx.compose.animation.fadeOut(animationSpec = tween(200))
        ) {
            ExitoToponimo(estado, viewModel, onVolver)
        }
    }
}

// ============================================================================
// PASO 1: FORMULARIO DE BÚSQUEDA (con scroll, dropdowns reales, responsive)
// ============================================================================

@Composable
private fun FormularioBusqueda(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
    // Provincias de España para el dropdown
    val provincias = remember {
        listOf(
            "Álava", "Albacete", "Alicante", "Almería", "Asturias", "Ávila", "Badajoz",
            "Balears (Illes)", "Barcelona", "Burgos", "Cáceres", "Cádiz", "Cantabria",
            "Castellón", "Ceuta", "Ciudad Real", "Córdoba", "Cuenca", "Girona",
            "Granada", "Guadalajara", "Guipúzcoa", "Huelva", "Huesca", "Jaén",
            "León", "Lleida", "Lugo", "Madrid", "Málaga", "Melilla", "Murcia",
            "Navarra", "Ourense", "Palencia", "Palmas (Las)", "Pontevedra",
            "Rioja (La)", "Salamanca", "Santa Cruz de Tenerife", "Segovia",
            "Sevilla", "Soria", "Tarragona", "Teruel", "Toledo", "Valencia",
            "Valladolid", "Vizcaya", "Zamora", "Zaragoza"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 100.dp) // espacio para botones fijos
    ) {
        Text(text = "Busca el lugar por su nombre", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Cuantos más datos añadas, más fácil será encontrar el punto correcto.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))

        CampoTexto(
            etiqueta = "Nombre del lugar",
            obligatorio = true,
            valor = estado.toponimo,
            onCambio = viewModel::onToponimoChange,
            error = estado.errorToponimo,
            placeholder = "Ej. Mirador de Valdeiero",
            icono = Icons.Filled.Search
        )
        Spacer(Modifier.height(11.dp))

        Text(text = "Acota la búsqueda (opcional)", color = TextoPrimario, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectorExpandible(
                etiqueta = "Provincia",
                valor = estado.provincia,
                opciones = provincias,
                onSeleccion = viewModel::onProvinciaChange,
                placeholder = "Todas",
                icono = Icons.Filled.ArrowDropDown,
                modifier = Modifier.weight(1f)
            )
            SelectorExpandible(
                etiqueta = "Municipio",
                valor = estado.municipio,
                opciones = remember { obtenerMunicipiosPorProvincia(estado.provincia) },
                onSeleccion = viewModel::onMunicipioChange,
                placeholder = "Cualquiera",
                icono = Icons.Filled.ArrowDropDown,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))

        AvisoAnimado(
            color = AzulClaro,
            icono = Icons.Filled.Info,
            tinteIcono = Azul,
            titulo = "Sugerencias",
            cuerpo = "Prueba el nombre local, evita artículos y añade el municipio si hay varios lugares iguales."
        )

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAnimado(
                color = AvisoFondo,
                icono = Icons.Filled.Warning,
                tinteIcono = Color(0xFFB7791F),
                cuerpo = estado.mensajeError!!
            )
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimarioAnimado(
            texto = "Buscar topónimo",
            icono = Icons.Filled.Search,
            onClick = { viewModel.buscarToponimo() },
            habilitado = !estado.cargando && !estado.toponimoVacio,
            cargando = estado.cargando
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().height(40.dp)) {
            Text(text = "Volver", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ============================================================================
// PASO 2: RESULTADOS CON MAPA Y ALTERNATIVAS SELECCIONABLES
// ============================================================================

@Composable
private fun ResultadosToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    val alternativasVisibles = remember { mutableStateOf(estado.alternativas) }
    val mapaCargando = remember { mutableStateOf(false) }

    // Si no hay alternativas pero tenemos toponimo, buscar alternativas reales
    LaunchedEffect(estado.toponimo, estado.paso) {
        if (estado.paso == PasoAltaToponimo.RESULTADOS && estado.alternativas.isEmpty() && estado.toponimo.isNotBlank() && !mapaCargando.value) {
            mapaCargando.value = true
            // La búsqueda de alternativas se maneja en el ViewModel
            viewModel.buscarAlternativas(estado.toponimo, estado.provincia, estado.municipio)
                .collect { alternativas ->
                    alternativasVisibles.value = alternativas
                    mapaCargando.value = false
                }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AvisoAnimado(
            color = AvisoFondo,
            icono = Icons.Filled.Info,
            tinteIcono = Color(0xFFB7791F),
            titulo = "No encontramos una coincidencia exacta",
            cuerpo = "Buscaste \"${estado.toponimo}\" y no hay un topónimo oficial con ese nombre. Te proponemos alternativas cercanas para que puedas seleccionar la correcta."
        )
        Spacer(Modifier.height(13.dp))

        ChipConsulta(
            texto = "Consulta: ${estado.toponimo}",
            onEditar = { viewModel.volverAFormulario() }
        )
        Spacer(Modifier.height(13.dp))

        // Mostrar mapa con pins de las alternativas si hay resultados
        if (alternativasVisibles.value.isNotEmpty()) {
            MapaConPins(
                alternativas = alternativasVisibles.value,
                seleccionada = alternativasVisibles.value[estado.indiceSeleccionado],
                altura = 220.dp
            )
            Spacer(Modifier.height(13.dp))
        }

        Text(text = "Quizás te referías a…", color = TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))

        AnimatedVisibility(visible = alternativasVisibles.value.isNotEmpty()) {
            Column {
                alternativasVisibles.value.forEachIndexed { indice, alt ->
                    TarjetaResultado(
                        nombre = alt.nombre,
                        ubicacion = alt.ubicacion,
                        descripcion = alt.descripcion,
                        latitud = alt.latitud,
                        longitud = alt.longitud,
                        seleccionado = indice == estado.indiceSeleccionado,
                        onClick = { viewModel.seleccionarAlternativa(indice) }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }

        AnimatedVisibility(visible = alternativasVisibles.value.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)) {
                AvisoAnimado(
                    color = AvisoFondo,
                    icono = Icons.Filled.Warning,
                    tinteIcono = Color(0xFFB7791F),
                    titulo = "Sin alternativas encontradas",
                    cuerpo = if (mapaCargando.value) "Buscando alternativas…" else "Intenta con otro nombre, añade el municipio o prueba otra forma de alta."
                )
            }
        }

        if (mapaCargando.value) {
            Spacer(Modifier.height(8.dp))
            AvisoAnimado(
                color = AzulClaro,
                icono = Icons.Filled.HourglassBottom,
                tinteIcono = Azul,
                cuerpo = "Buscando alternativas en el mapa…"
            )
        }

        Spacer(Modifier.height(13.dp))
        AvisoAnimado(
            color = AvisoFondo,
            icono = Icons.Filled.Warning,
            tinteIcono = Color(0xFFB7791F),
            cuerpo = "Si ninguna alternativa coincide, puedes volver a editar la búsqueda o intentar otra forma de alta."
        )

        Spacer(Modifier.height(16.dp))
        BotonPrimarioAnimado(
            texto = "Seleccionar alternativa",
            icono = Icons.Filled.ArrowForward,
            onClick = {
                if (alternativasVisibles.value.isNotEmpty()) {
                    viewModel.seleccionarAlternativa(estado.indiceSeleccionado)
                }
            },
            habilitado = alternativasVisibles.value.isNotEmpty()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = viewModel::volverAFormulario,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BordeSecundario),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Azul
            )
        ) {
            Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = Azul, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(9.dp))
            Text(text = "Volver a editar la búsqueda", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ============================================================================
// MAPA CON PINS DE ALTERNATIVAS
// ============================================================================

@Composable
private fun MapaConPins(
    alternativas: List<AlternativaToponimo>,
    seleccionada: AlternativaToponimo,
    altura: Dp
) {
    // Usar la primera alternativa como centro del mapa, o la seleccionada
    val centro = seleccionada
    MapaEstatico(
        latitud = centro.latitud,
        longitud = centro.longitud,
        altura = altura,
        zoom = 12
    )
}

// ============================================================================
// BUSCAR ALTERNATIVAS REALES (simulado con geocodificador)
// ============================================================================

private suspend fun buscarAlternativasReales(
    toponimo: String,
    provincia: String,
    municipio: String,
    geocodificadorRepo: GeocodificadorRepo
): kotlinx.coroutines.flow.Flow<List<AlternativaToponimo>> = kotlinx.coroutines.flow.flow {
    // Construir queries variadas para buscar alternativas
    val queries = mutableListOf<String>()
    queries.add(toponimo)
    if (municipio.isNotBlank()) queries.add("$toponimo, $municipio")
    if (provincia.isNotBlank()) queries.add("$toponimo, $provincia")
    queries.add("$toponimo, España")

    val resultados = mutableListOf<AlternativaToponimo>()
    val procesados = mutableSetOf<String>()

    for (query in queries) {
        if (resultados.size >= 5) break
        try {
            val coords = geocodificadorRepo.geocodificar(query)
            coords?.let { c ->
                val key = "${c.latitud},${c.longitud}"
                if (key !in procesados) {
                    procesados.add(key)
                    resultados.add(AlternativaToponimo(
                        nombre = toponimo,
                        ubicacion = extraerUbicacion(query),
                        descripcion = "Resultado de geocodificación",
                        latitud = c.latitud,
                        longitud = c.longitud
                    ))
                }
            }
        } catch (e: Exception) {
            // Ignorar errores individuales
        }
    }

    // Si no hay resultados reales, generar algunos simulados basados en el toponimo
    if (resultados.isEmpty()) {
        resultados.addAll(generarAlternativasSimuladas(toponimo, provincia, municipio))
    }

    emit(resultados.take(5))
}

private fun extraerUbicacion(query: String): String {
    val partes = query.split(",").map { it.trim() }
    return if (partes.size > 1) partes.drop(1).joinToString(", ") else "Ubicación desconocida"
}

private fun generarAlternativasSimuladas(toponimo: String, provincia: String, municipio: String): List<AlternativaToponimo> {
    // Generar variaciones simuladas del toponimo con coordenadas ligeramente diferentes
    val base = toponimo.lowercase()
    val variaciones = listOf(
        "${toponimo} Alto",
        "${toponimo} Bajo",
        "${toponimo} Norte",
        "${toponimo} Sur",
        "${toponimo} Este",
        "${toponimo} Oeste",
        "Cerro $toponimo",
        "Pico $toponimo",
        "Monte $toponimo"
    )

    return variaciones.mapIndexed { i, nombre ->
        // Coordenadas base aproximadas para España (Madrid como referencia)
        val latBase = 40.4168
        val lonBase = -3.7038
        val offset = 0.05 * (i + 1)
        AlternativaToponimo(
            nombre = nombre,
            ubicacion = if (municipio.isNotBlank()) municipio else (if (provincia.isNotBlank()) provincia else "España"),
            descripcion = "Alternativa sugerida",
            latitud = latBase + (offset * (if (i % 2 == 0) 1 else -1)),
            longitud = lonBase + (offset * (if (i % 3 == 0) 1 else -1))
        )
    }.take(5)
}

// ============================================================================
// MUNICIPIOS POR PROVINCIA (datos simplificados)
// ============================================================================

private fun obtenerMunicipiosPorProvincia(provincia: String): List<String> {
    return when (provincia) {
        "Madrid" -> listOf("Madrid", "Alcalá de Henares", "Fuenlabrada", "Leganés", "Getafe", "Móstoles", "Alcorcón", "Torrejón de Ardoz", "Parla", "Alcobendas")
        "Barcelona" -> listOf("Barcelona", "Hospitalet de Llobregat", "Badalona", "Terrassa", "Sabadell", "Mataró", "Santa Coloma de Gramenet", "Sant Cugat del Vallès")
        "Valencia" -> listOf("Valencia", "Gandia", "Torrent", "Paterna", "Sagunto", "Alcoy", "Ontinyent", "Xàtiva")
        "Sevilla" -> listOf("Sevilla", "Dos Hermanas", "Alcalá de Guadaíra", "Utrera", "Écija", "Los Palacios y Villafranca")
        "Zaragoza" -> listOf("Zaragoza", "Calatayud", "Ejea de los Caballeros", "Tarazona", "Caspe")
        "Málaga" -> listOf("Málaga", "Marbella", "Vélez-Málaga", "Fuengirola", "Torremolinos", "Benalmádena", "Estepona")
        "Murcia" -> listOf("Murcia", "Cartagena", "Lorca", "Molina de Segura", "Alcantarilla", "Yecla")
        "Las Palmas" -> listOf("Las Palmas de Gran Canaria", "Telde", "Santa Lucía de Tirajana", "Arrecife", "Puerto del Rosario")
        "Bilbao" -> listOf("Bilbao", "Barakaldo", "Getxo", "Portugalete", "Santurtzi", "Basauri")
        "Alicante" -> listOf("Alicante", "Elche", "Torrevieja", "Orihuela", "Benidorm", "Alcoy", "Elda")
        else -> listOf("Capital", "Municipio 1", "Municipio 2", "Municipio 3")
    }
}

// ============================================================================
// PASO 2 ALT: PREVISUALIZACIÓN
// ============================================================================

@Composable
private fun PrevisualizacionToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    val alt = estado.alternativaSeleccionada ?: return

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Revisa la ubicación antes de crear el lugar", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Seleccionamos la alternativa más cercana a tu búsqueda. Confirma que el punto y el nombre coinciden con el lugar que quieres guardar.",
            color = TextoSecundario,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(13.dp))

        ChipConsulta(
            texto = "Consulta: ${alt.nombre}",
            onEditar = { viewModel.volverAFormulario() }
        )
        Spacer(Modifier.height(13.dp))

        TarjetaFicha(
            nombre = alt.nombre,
            ubicacion = alt.ubicacion,
            descripcion = alt.descripcion,
            latitud = alt.latitud,
            longitud = alt.longitud
        )
        Spacer(Modifier.height(13.dp))

        // Mapa real con la ubicación seleccionada
        MapaEstatico(
            latitud = alt.latitud,
            longitud = alt.longitud,
            altura = 188.dp
        )
        Spacer(Modifier.height(13.dp))

        AvisoAnimado(
            color = AzulClaro,
            icono = Icons.Filled.Info,
            tinteIcono = Azul,
            titulo = "Antes de confirmar",
            cuerpo = "Si este punto no es el correcto, puedes volver a las alternativas y elegir otra opción."
        )

        if (estado.mensajeError != null) {
            Spacer(Modifier.height(12.dp))
            AvisoAnimado(
                color = AvisoFondo,
                icono = Icons.Filled.Warning,
                tinteIcono = Color(0xFFB7791F),
                cuerpo = estado.mensajeError!!
            )
        }

        Spacer(Modifier.height(16.dp))
        BotonPrimarioAnimado(
            texto = "Confirmar lugar",
            icono = Icons.Filled.Check,
            onClick = viewModel::confirmar,
            habilitado = !estado.guardando,
            cargando = estado.guardando
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = viewModel::volverAAlternativas,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BordeSecundario),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Azul
            )
        ) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = null, tint = Azul, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(9.dp))
            Text(text = "Volver a las alternativas", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ============================================================================
// PASO 3: ÉXITO
// ============================================================================

@Composable
private fun ExitoToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
    val alt = estado.alternativaSeleccionada
    val lugar = estado.lugarCreado

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Confirmación visual animada
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ExitoFondo),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ExitoTexto),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(text = "¡Lugar creado!", color = TextoPrimario, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Has confirmado el topónimo y ya puedes usarlo en tus rutas.",
            color = TextoSecundario,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(16.dp))

        MapaEstatico(
            latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
            longitud = lugar?.longitud ?: alt?.longitud ?: 0.0,
            altura = 190.dp
        )
        Spacer(Modifier.height(16.dp))

        TarjetaDatosGuardados(
            nombre = lugar?.nombre ?: alt?.nombre ?: "",
            ubicacion = alt?.ubicacion ?: "",
            latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
            longitud = lugar?.longitud ?: alt?.longitud ?: 0.0
        )
        Spacer(Modifier.height(12.dp))

        AvisoAnimado(
            color = ExitoFondo,
            icono = Icons.Filled.Check,
            tinteIcono = ExitoTexto,
            cuerpo = "La ubicación ya está guardada."
        )

        Spacer(Modifier.height(16.dp))
        BotonPrimarioAnimado(
            texto = "Añadir a una ruta",
            icono = Icons.Filled.Route,
            onClick = { /* TODO: navegar a HU18 */ }
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { viewModel.reiniciar(); onVolver() },
            modifier = Modifier.fillMaxWidth().height(40.dp)
        ) {
            Text(text = "Volver a lugares", color = TextoSecundario, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
