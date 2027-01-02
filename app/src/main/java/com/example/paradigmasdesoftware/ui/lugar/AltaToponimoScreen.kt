package com.example.paradigmasdesoftware.ui.lugar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paradigmasdesoftware.ui.common.AvisoAnimado
import com.example.paradigmasdesoftware.ui.common.AvisoFondo
import com.example.paradigmasdesoftware.ui.common.AvisoIcono
import com.example.paradigmasdesoftware.ui.common.Azul
import com.example.paradigmasdesoftware.ui.common.AzulClaro
import com.example.paradigmasdesoftware.ui.common.BordeSecundario
import com.example.paradigmasdesoftware.ui.common.BotonPrimarioAnimado
import com.example.paradigmasdesoftware.ui.common.CabeceraFlujo
import com.example.paradigmasdesoftware.ui.common.CampoTexto
import com.example.paradigmasdesoftware.ui.common.ChipConsulta
import com.example.paradigmasdesoftware.ui.common.ExitoFondo
import com.example.paradigmasdesoftware.ui.common.ExitoTexto
import com.example.paradigmasdesoftware.ui.common.GrisClaro
import com.example.paradigmasdesoftware.ui.common.MapaConMarcadores
import com.example.paradigmasdesoftware.ui.common.MapaEstatico
import com.example.paradigmasdesoftware.ui.common.MarcadorMapa
import com.example.paradigmasdesoftware.ui.common.SelectorExpandible
import com.example.paradigmasdesoftware.ui.common.TarjetaDatosGuardados
import com.example.paradigmasdesoftware.ui.common.TarjetaFicha
import com.example.paradigmasdesoftware.ui.common.TarjetaResultado
import com.example.paradigmasdesoftware.ui.common.TextoPrimario
import com.example.paradigmasdesoftware.ui.common.TextoSecundario

/**
 * Pantalla de alta de un lugar de interés por TOPÓNIMO (HU07).
 *
 * Patrón MVVM: dibuja [AltaToponimoUiState] y envía eventos a [AltaToponimoViewModel].
 * Adapta los frames de Figma (2:1054, 2:972, 2:888, 2:796) a cualquier tamaño
 * de pantalla con animaciones fluidas y mapa real de Mapbox.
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

    val accionVolverCabecera: () -> Unit = when (estado.paso) {
        PasoAltaToponimo.FORMULARIO -> onVolver
        PasoAltaToponimo.RESULTADOS -> viewModel::volverAFormulario
        PasoAltaToponimo.PREVISUALIZACION -> viewModel::volverAAlternativas
        PasoAltaToponimo.EXITO -> {
            { viewModel.reiniciar(); onVolver() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        CabeceraFlujo(
            onVolver = accionVolverCabecera,
            textoAccion = if (estado.paso == PasoAltaToponimo.EXITO) "Lugares" else "Cancelar",
            contextoAccion = when (estado.paso) {
                PasoAltaToponimo.FORMULARIO -> "Nuevo lugar"
                PasoAltaToponimo.RESULTADOS -> "Búsqueda"
                PasoAltaToponimo.PREVISUALIZACION -> "Confirmación"
                PasoAltaToponimo.EXITO -> "Creado"
            },
            etiqueta = "ALTA POR TOPÓNIMO",
            paso = pasoActual,
            onAccion = {
                viewModel.reiniciar()
                onVolver()
            }
        )
        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = estado.paso,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                val adelante = targetState.ordinal >= initialState.ordinal
                if (adelante) {
                    (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 5 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 5 })
                } else {
                    (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 5 }) togetherWith
                        (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 5 })
                }
            },
            label = "transicion_alta_toponimo"
        ) { paso ->
            when (paso) {
                PasoAltaToponimo.FORMULARIO -> FormularioBusqueda(estado, viewModel, onVolver)
                PasoAltaToponimo.RESULTADOS -> ResultadosToponimo(estado, viewModel)
                PasoAltaToponimo.PREVISUALIZACION -> PrevisualizacionToponimo(estado, viewModel)
                PasoAltaToponimo.EXITO -> ExitoToponimo(estado, viewModel, onVolver)
            }
        }
    }
}

// ============================================================================
// PASO 1: FORMULARIO DE BÚSQUEDA (Figma 2:1054 - responsive, sin recortes)
// ============================================================================

@Composable
private fun FormularioBusqueda(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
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
    val municipios = remember(estado.provincia) {
        obtenerMunicipiosPorProvincia(estado.provincia)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Busca el lugar por su nombre",
                color = TextoPrimario,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cuantos más datos añadas, más fácil será encontrar el punto correcto.",
                color = TextoSecundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(16.dp))

            CampoTexto(
                etiqueta = "Nombre del lugar",
                obligatorio = true,
                valor = estado.toponimo,
                onCambio = viewModel::onToponimoChange,
                error = estado.errorToponimo,
                placeholder = "Ej. Mirador de Valdehierro",
                icono = Icons.Filled.Search,
                accionTeclado = ImeAction.Search
            )
            Spacer(Modifier.height(14.dp))

            Text(
                text = "Acota la búsqueda (opcional)",
                color = TextoPrimario,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectorExpandible(
                    etiqueta = null,
                    valor = estado.provincia,
                    opciones = provincias,
                    onSeleccion = viewModel::onProvinciaChange,
                    placeholder = "Provincia",
                    iconoIzquierda = Icons.Filled.Map,
                    modifier = Modifier.weight(1f)
                )
                SelectorExpandible(
                    etiqueta = null,
                    valor = estado.municipio,
                    opciones = municipios,
                    onSeleccion = viewModel::onMunicipioChange,
                    placeholder = if (estado.provincia.isBlank()) "Elige provincia" else "Todos",
                    iconoIzquierda = Icons.Filled.LocationCity,
                    habilitado = estado.provincia.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(14.dp))

            Text(
                text = "SUGERENCIAS",
                color = TextoSecundario,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.height(6.dp))
            AvisoAnimado(
                color = GrisClaro,
                icono = Icons.Filled.Lightbulb,
                tinteIcono = Azul,
                cuerpo = "Prueba el nombre local, evita artículos y añade el municipio si hay varios lugares iguales."
            )

            if (estado.mensajeError != null) {
                Spacer(Modifier.height(12.dp))
                AvisoAnimado(
                    color = AvisoFondo,
                    icono = Icons.Filled.Warning,
                    tinteIcono = AvisoIcono,
                    cuerpo = estado.mensajeError
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // Botones fijos en la parte inferior para que siempre sean visibles en pantalla
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimarioAnimado(
                texto = "Buscar topónimo",
                icono = Icons.Filled.Search,
                onClick = viewModel::buscarToponimo,
                habilitado = !estado.cargando && !estado.toponimoVacio,
                cargando = estado.cargando
            )
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Text(
                    text = "Volver",
                    color = TextoSecundario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============================================================================
// PASO 2: RESULTADOS CON MAPA REAL Y ALTERNATIVAS SELECCIONABLES (Figma 2:972)
// ============================================================================

@Composable
private fun ResultadosToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    val hayOpciones = estado.alternativas.isNotEmpty()
    val marcadores = remember(estado.alternativas) {
        estado.alternativas.map { MarcadorMapa(it.latitud, it.longitud, it.nombre) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            if (hayOpciones) {
                Text(
                    text = "Selecciona el lugar correcto",
                    color = TextoPrimario,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Encontramos ${estado.alternativas.size} opciones para \"${estado.toponimo.trim()}\". Toca una para localizarla en el mapa.",
                    color = TextoSecundario,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            } else {
                Text(
                    text = "No encontramos coincidencias",
                    color = TextoPrimario,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Buscaste \"${estado.toponimo.trim()}\" y no obtuvimos resultados geográficos.",
                    color = TextoSecundario,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
            Spacer(Modifier.height(10.dp))

            ChipConsulta(
                texto = estado.toponimo.trim(),
                onEditar = viewModel::volverAFormulario
            )
            Spacer(Modifier.height(12.dp))

            if (hayOpciones) {
                MapaConMarcadores(
                    marcadores = marcadores,
                    indiceSeleccionado = estado.indiceSeleccionado,
                    altura = 195.dp,
                    zoom = 11
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OPCIONES DISPONIBLES (${estado.alternativas.size})",
                        color = TextoSecundario,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                    if (estado.alternativas.size > 3) {
                        Text(
                            text = "Desliza para ver más",
                            color = Azul,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))

                estado.alternativas.forEachIndexed { indice, alt ->
                    TarjetaResultado(
                        nombre = alt.nombre,
                        ubicacion = alt.ubicacion,
                        descripcion = alt.descripcion,
                        latitud = alt.latitud,
                        longitud = alt.longitud,
                        seleccionado = indice == estado.indiceSeleccionado,
                        onClick = { viewModel.resaltarAlternativa(indice) }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Spacer(Modifier.height(4.dp))
                AvisoAnimado(
                    color = AzulClaro,
                    icono = Icons.Filled.Info,
                    tinteIcono = Azul,
                    cuerpo = "Si ninguna alternativa coincide, puedes volver a editar la búsqueda."
                )
            } else {
                AvisoAnimado(
                    color = AvisoFondo,
                    icono = Icons.Filled.Warning,
                    tinteIcono = AvisoIcono,
                    titulo = "Sin resultados",
                    cuerpo = estado.mensajeError
                        ?: "Intenta con otro nombre, añade la provincia o prueba con coordenadas."
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // Botones fijos inferiores
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            if (hayOpciones) {
                BotonPrimarioAnimado(
                    texto = "Seleccionar alternativa",
                    icono = Icons.Filled.Map,
                    onClick = viewModel::avanzarAPrevisualizacion,
                    habilitado = true
                )
                Spacer(Modifier.height(6.dp))
            }
            OutlinedButton(
                onClick = viewModel::volverAFormulario,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BordeSecundario),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Azul
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Volver a editar la búsqueda",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============================================================================
// PASO 2 ALT: PREVISUALIZACIÓN Y CONFIRMACIÓN (Figma 2:888)
// ============================================================================

@Composable
private fun PrevisualizacionToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel
) {
    val alt = estado.alternativaSeleccionada ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Revisa la ubicación antes de crear el lugar",
                color = TextoPrimario,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Confirma que el punto en el mapa y el nombre coinciden con el lugar que quieres guardar.",
                color = TextoSecundario,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(12.dp))

            TarjetaFicha(
                nombre = alt.nombre,
                ubicacion = alt.ubicacion,
                descripcion = alt.descripcion,
                latitud = alt.latitud,
                longitud = alt.longitud
            )
            Spacer(Modifier.height(12.dp))

            MapaEstatico(
                latitud = alt.latitud,
                longitud = alt.longitud,
                altura = 210.dp,
                zoom = 14
            )
            Spacer(Modifier.height(12.dp))

            AvisoAnimado(
                color = AzulClaro,
                icono = Icons.Filled.Info,
                tinteIcono = Azul,
                titulo = "Antes de confirmar",
                cuerpo = "Si este punto no es el correcto, puedes volver a las alternativas y elegir otra opción."
            )

            if (estado.mensajeError != null) {
                Spacer(Modifier.height(10.dp))
                AvisoAnimado(
                    color = AvisoFondo,
                    icono = Icons.Filled.Warning,
                    tinteIcono = AvisoIcono,
                    cuerpo = estado.mensajeError
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimarioAnimado(
                texto = "Confirmar lugar",
                icono = Icons.Filled.Check,
                onClick = viewModel::confirmar,
                habilitado = !estado.guardando,
                cargando = estado.guardando
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = viewModel::volverAAlternativas,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BordeSecundario),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Azul
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Volver a las alternativas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============================================================================
// PASO 3: ÉXITO (Figma 2:796)
// ============================================================================

@Composable
private fun ExitoToponimo(
    estado: AltaToponimoUiState,
    viewModel: AltaToponimoViewModel,
    onVolver: () -> Unit
) {
    val alt = estado.alternativaSeleccionada
    val lugar = estado.lugarCreado

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "¡Lugar creado!",
                color = TextoPrimario,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Has confirmado el topónimo y ya puedes usarlo en tus rutas.",
                color = TextoSecundario,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(14.dp))

            MapaEstatico(
                latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
                longitud = lugar?.longitud ?: alt?.longitud ?: 0.0,
                altura = 185.dp,
                zoom = 14
            )
            Spacer(Modifier.height(14.dp))

            TarjetaDatosGuardados(
                nombre = alt?.nombre ?: lugar?.nombre ?: "",
                ubicacion = alt?.ubicacion ?: "",
                latitud = lugar?.latitud ?: alt?.latitud ?: 0.0,
                longitud = lugar?.longitud ?: alt?.longitud ?: 0.0
            )
            Spacer(Modifier.height(10.dp))

            AvisoAnimado(
                color = ExitoFondo,
                icono = Icons.Filled.Check,
                tinteIcono = ExitoTexto,
                cuerpo = "La ubicación ya está guardada en tus lugares de interés."
            )
            Spacer(Modifier.height(12.dp))
        }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            BotonPrimarioAnimado(
                texto = "Volver a mis lugares",
                icono = Icons.Filled.Route,
                onClick = { viewModel.reiniciar(); onVolver() }
            )
        }
    }
}

// ============================================================================
// MUNICIPIOS POR PROVINCIA
// ============================================================================

private fun obtenerMunicipiosPorProvincia(provincia: String): List<String> = when (provincia) {
    "Álava" -> listOf("Vitoria-Gasteiz", "Llodio", "Amurrio", "Salvatierra", "Laguardia")
    "Albacete" -> listOf("Albacete", "Hellín", "Villarrobledo", "Almansa", "La Roda")
    "Alicante" -> listOf("Alicante", "Elche", "Torrevieja", "Orihuela", "Benidorm", "Alcoy", "Dénia", "Jávea", "Elda", "Villena", "Calpe")
    "Almería" -> listOf("Almería", "Roquetas de Mar", "El Ejido", "Níjar", "Vícar", "Adra", "Mojácar")
    "Asturias" -> listOf("Oviedo", "Gijón", "Avilés", "Siero", "Langreo", "Mieres", "Cangas de Onís", "Llanes")
    "Ávila" -> listOf("Ávila", "Arévalo", "Arenas de San Pedro", "Las Navas del Marqués", "El Barco de Ávila")
    "Badajoz" -> listOf("Badajoz", "Mérida", "Don Benito", "Almendralejo", "Villanueva de la Serena", "Zafra")
    "Balears (Illes)" -> listOf("Palma", "Calvià", "Ibiza", "Manacor", "Mahón", "Ciutadella", "Inca", "Alcúdia")
    "Barcelona" -> listOf("Barcelona", "Hospitalet de Llobregat", "Badalona", "Terrassa", "Sabadell", "Mataró", "Sitges", "Manresa", "Vic")
    "Burgos" -> listOf("Burgos", "Miranda de Ebro", "Aranda de Duero", "Briviesca", "Lerma")
    "Cáceres" -> listOf("Cáceres", "Plasencia", "Navalmoral de la Mata", "Coria", "Trujillo", "Miajadas")
    "Cádiz" -> listOf("Cádiz", "Jerez de la Frontera", "Algeciras", "San Fernando", "El Puerto de Santa María", "Chiclana", "Tarifa", "Rota")
    "Cantabria" -> listOf("Santander", "Torrelavega", "Castro-Urdiales", "Camargo", "Laredo", "Santoña", "Comillas", "Potes")
    "Castellón" -> listOf("Castellón de la Plana", "Vila-real", "Burriana", "La Vall d'Uixó", "Vinaròs", "Benicarló", "Almassora", "Onda", "Benicàssim", "Nules", "Segorbe", "Peñíscola", "Morella", "Alcalà de Xivert", "Oropesa del Mar")
    "Ceuta" -> listOf("Ceuta")
    "Ciudad Real" -> listOf("Ciudad Real", "Puertollano", "Tomelloso", "Alcázar de San Juan", "Valdepeñas", "Daimiel")
    "Córdoba" -> listOf("Córdoba", "Lucena", "Puente Genil", "Montilla", "Priego de Córdoba", "Cabra")
    "Cuenca" -> listOf("Cuenca", "Tarancón", "Quintanar del Rey", "Las Pedroñeras", "San Clemente")
    "Girona" -> listOf("Girona", "Figueres", "Blanes", "Lloret de Mar", "Olot", "Salt", "Roses", "Cadaqués")
    "Granada" -> listOf("Granada", "Motril", "Almuñécar", "Armilla", "Maracena", "Guadix", "Baza", "Loja", "Monachil")
    "Guadalajara" -> listOf("Guadalajara", "Azuqueca de Henares", "Alovera", "El Casar", "Sigüenza", "Molina de Aragón", "Pastrana")
    "Guipúzcoa" -> listOf("San Sebastián", "Irún", "Errenteria", "Eibar", "Zarautz", "Hondarribia", "Tolosa")
    "Huelva" -> listOf("Huelva", "Lepe", "Almonte", "Isla Cristina", "Ayamonte", "Moguer", "Aracena")
    "Huesca" -> listOf("Huesca", "Monzón", "Barbastro", "Fraga", "Jaca", "Sabiñánigo", "Aínsa")
    "Jaén" -> listOf("Jaén", "Linares", "Andújar", "Úbeda", "Martos", "Alcalá la Real", "Baeza", "Cazorla")
    "León" -> listOf("León", "Ponferrada", "San Andrés del Rabanedo", "Astorga", "La Bañeza", "Villafranca del Bierzo")
    "Lleida" -> listOf("Lleida", "Tàrrega", "Balaguer", "Mollerussa", "La Seu d'Urgell", "Vielha")
    "Lugo" -> listOf("Lugo", "Monforte de Lemos", "Viveiro", "Vilalba", "Sarria", "Ribadeo")
    "Madrid" -> listOf("Madrid", "Alcalá de Henares", "Móstoles", "Fuenlabrada", "Leganés", "Getafe", "Alcorcón", "Cercedilla", "Navacerrada", "Aranjuez", "San Lorenzo de El Escorial", "San Martín de Valdeiglesias")
    "Málaga" -> listOf("Málaga", "Marbella", "Mijas", "Vélez-Málaga", "Fuengirola", "Torremolinos", "Benalmádena", "Estepona", "Ronda", "Antequera", "Nerja")
    "Melilla" -> listOf("Melilla")
    "Murcia" -> listOf("Murcia", "Cartagena", "Lorca", "Molina de Segura", "Alcantarilla", "Águilas", "Yecla", "Cieza", "Jumilla")
    "Navarra" -> listOf("Pamplona", "Tudela", "Barañáin", "Burlada", "Estella", "Tafalla", "Olite")
    "Ourense" -> listOf("Ourense", "O Carballiño", "Verín", "O Barco de Valdeorras", "Xinzo de Limia", "Allariz")
    "Palencia" -> listOf("Palencia", "Aguilar de Campoo", "Guardo", "Venta de Baños", "Cervera de Pisuerga")
    "Palmas (Las)" -> listOf("Las Palmas de Gran Canaria", "Telde", "Santa Lucía de Tirajana", "Arrecife", "Puerto del Rosario", "San Bartolomé de Tirajana")
    "Pontevedra" -> listOf("Vigo", "Pontevedra", "Vilagarcía de Arousa", "Redondela", "Cangas", "Marín", "Sanxenxo", "Baiona")
    "Rioja (La)" -> listOf("Logroño", "Calahorra", "Arnedo", "Haro", "Alfaro", "Nájera", "Santo Domingo de la Calzada")
    "Salamanca" -> listOf("Salamanca", "Santa Marta de Tormes", "Béjar", "Ciudad Rodrigo", "Villamayor", "La Alberca")
    "Santa Cruz de Tenerife" -> listOf("Santa Cruz de Tenerife", "San Cristóbal de La Laguna", "Arona", "Adeje", "Puerto de la Cruz", "La Orotava")
    "Segovia" -> listOf("Segovia", "El Espinar", "Cuéllar", "Real Sitio de San Ildefonso", "Pedraza")
    "Sevilla" -> listOf("Sevilla", "Dos Hermanas", "Alcalá de Guadaíra", "Utrera", "Mairena del Aljarafe", "Écija", "Carmona", "Osuna")
    "Soria" -> listOf("Soria", "Almazán", "El Burgo de Osma", "Ólvega", "San Esteban de Gormaz")
    "Tarragona" -> listOf("Tarragona", "Reus", "El Vendrell", "Cambrils", "Tortosa", "Salou", "Valls")
    "Teruel" -> listOf("Teruel", "Alcañiz", "Andorra", "Calamocha", "Albarracín")
    "Toledo" -> listOf("Toledo", "Talavera de la Reina", "Illescas", "Seseña", "Ocaña", "Consuegra")
    "Valencia" -> listOf("Valencia", "Sagunto", "Puerto de Sagunto", "Torrent", "Gandía", "Paterna", "Mislata", "Burjassot", "Ontinyent", "Xàtiva", "Cullera", "Sueca", "Alzira", "Requena", "Riba-roja de Túria")
    "Valladolid" -> listOf("Valladolid", "Laguna de Duero", "Medina del Campo", "Arroyo de la Encomienda", "Tordesillas", "Peñafiel")
    "Vizcaya" -> listOf("Bilbao", "Barakaldo", "Getxo", "Portugalete", "Santurtzi", "Basauri", "Durango", "Bermeo", "Gernika-Lumo")
    "Zamora" -> listOf("Zamora", "Benavente", "Toro", "Puebla de Sanabria")
    "Zaragoza" -> listOf("Zaragoza", "Calatayud", "Utebo", "Ejea de los Caballeros", "Tarazona", "Caspe", "Jaca")
    else -> emptyList()
}
