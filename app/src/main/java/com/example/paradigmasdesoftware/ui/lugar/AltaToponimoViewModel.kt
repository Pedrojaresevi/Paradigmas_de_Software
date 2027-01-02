package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.ToponymNotFoundException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.modelo.Coordenadas
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.repositorio.GeocodificadorRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del flujo de alta por topónimo (HU07).
 *
 * Patrón MVVM: traduce las excepciones del dominio a estado de UI
 * ([AltaToponimoUiState]) y delega la búsqueda real en [GeocodificadorRepo]
 * (Mapbox Geocoding v6, hasta 5 alternativas) y el alta en [LugarInteresServicio].
 */
class AltaToponimoViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo,
    private val geocodificadorRepo: GeocodificadorRepo
) : ViewModel() {

    companion object {
        const val MSG_TOPONIMO_OBLIGATORIO = "Introduce un topónimo para buscar."
        const val MSG_TOPONIMO_NO_ENCONTRADO = "No se ha encontrado ninguna ubicación con ese nombre."
        const val MSG_SESION = "Debes iniciar sesión para guardar un lugar."
        const val MSG_USUARIO_NO_REGISTRADO = "El usuario no está registrado en la aplicación."
        const val MSG_SIN_CONEXION = "No hay conexión con el servicio. Inténtalo de nuevo."
        const val MSG_GUARDADO_NO_DISPONIBLE =
            "El guardado real aún no está disponible: el repositorio sigue en fase roja."
        const val MSG_ERROR_GENERICO = "No se ha podido completar la operación. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow(AltaToponimoUiState())
    val uiState: StateFlow<AltaToponimoUiState> = _uiState.asStateFlow()

    // ---------- Paso 1: formulario de búsqueda ----------

    fun onToponimoChange(nuevoToponimo: String) {
        _uiState.update {
            it.copy(toponimo = nuevoToponimo, errorToponimo = null, mensajeError = null)
        }
    }

    fun onProvinciaChange(nuevaProvincia: String) {
        _uiState.update {
            it.copy(
                provincia = nuevaProvincia,
                municipio = if (nuevaProvincia != it.provincia) "" else it.municipio,
                mensajeError = null
            )
        }
    }

    fun onMunicipioChange(nuevoMunicipio: String) {
        _uiState.update { it.copy(municipio = nuevoMunicipio, mensajeError = null) }
    }

    /**
     * Paso 1 → 2: consulta a Mapbox Geocoding API v6 hasta 5 alternativas reales.
     * Muestra la pantalla de resultados con mapa interactivo de pines para que el
     * usuario pueda seleccionar y localizar cualquiera de las opciones en el mapa.
     */
    fun buscarToponimo() {
        val estado = _uiState.value
        if (estado.toponimoVacio) {
            _uiState.update { it.copy(errorToponimo = MSG_TOPONIMO_OBLIGATORIO) }
            return
        }
        _uiState.update { it.copy(cargando = true, errorToponimo = null, mensajeError = null) }

        viewModelScope.launch {
            try {
                val resultados = geocodificadorRepo.buscarAlternativas(
                    consulta = estado.toponimo.trim(),
                    limite = 10,
                    provincia = estado.provincia.trim(),
                    municipio = estado.municipio.trim()
                )

                if (resultados.isEmpty()) {
                    val ambito = listOf(estado.municipio.trim(), estado.provincia.trim())
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    val msgNoEncontrado = if (ambito.isNotBlank()) {
                        "No se encontraron resultados para \"${estado.toponimo.trim()}\" en $ambito."
                    } else {
                        MSG_TOPONIMO_NO_ENCONTRADO
                    }
                    _uiState.update {
                        it.copy(
                            paso = PasoAltaToponimo.RESULTADOS,
                            alternativas = emptyList(),
                            indiceSeleccionado = 0,
                            alternativaSeleccionada = null,
                            cargando = false,
                            mensajeError = msgNoEncontrado
                        )
                    }
                    return@launch
                }

                val alternativas = resultados.map { r ->
                    AlternativaToponimo(
                        nombre = r.nombre,
                        ubicacion = r.ubicacion,
                        descripcion = r.descripcion,
                        latitud = r.latitud,
                        longitud = r.longitud
                    )
                }

                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.RESULTADOS,
                        alternativas = alternativas,
                        indiceSeleccionado = 0,
                        alternativaSeleccionada = alternativas.first(),
                        cargando = false,
                        mensajeError = null
                    )
                }
            } catch (conexion: NoConnectionException) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = MSG_SIN_CONEXION)
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = MSG_ERROR_GENERICO)
                }
            }
        }
    }

    // ---------- Paso 2: lista de alternativas con mapa ----------

    /**
     * Resalta una alternativa en la lista y la localiza inmediatamente en el mapa
     * (sin salir todavía del paso de resultados).
     */
    fun resaltarAlternativa(indice: Int) {
        val estado = _uiState.value
        if (indice in estado.alternativas.indices) {
            _uiState.update {
                it.copy(
                    indiceSeleccionado = indice,
                    alternativaSeleccionada = estado.alternativas[indice],
                    mensajeError = null
                )
            }
        }
    }

    /** Avanza a la pantalla de confirmación con la alternativa actualmente resaltada. */
    fun avanzarAPrevisualizacion() {
        val estado = _uiState.value
        val elegida = estado.alternativas.getOrNull(estado.indiceSeleccionado)
            ?: estado.alternativaSeleccionada
            ?: return
        _uiState.update {
            it.copy(
                alternativaSeleccionada = elegida,
                paso = PasoAltaToponimo.PREVISUALIZACION,
                mensajeError = null
            )
        }
    }

    /** Selecciona una alternativa y avanza directamente a previsualización. */
    fun seleccionarAlternativa(indice: Int) {
        resaltarAlternativa(indice)
        avanzarAPrevisualizacion()
    }

    /** Volver a editar la búsqueda (Paso 2 → Paso 1). */
    fun volverAFormulario() {
        _uiState.update {
            it.copy(
                paso = PasoAltaToponimo.FORMULARIO,
                mensajeError = null
            )
        }
    }

    // ---------- Paso 2 alt: previsualización → confirmar ----------

    /**
     * Paso 2 (previsualización) → Paso 3: pide el alta al servicio (SUT).
     * Traduce excepciones: sesión, usuario no registrado, topónimo no encontrado.
     */
    fun confirmar() {
        val estado = _uiState.value
        val alternativa = estado.alternativaSeleccionada ?: return
        if (estado.guardando) return

        _uiState.update { it.copy(guardando = true, mensajeError = null) }

        viewModelScope.launch {
            try {
                val email = autenticacionRepo.obtenerUsuarioActual()?.email ?: ""
                val lugar = lugarInteresServicio.darAltaPorToponimo(
                    emailUsuario = email,
                    toponimo = alternativa.nombre,
                    coordenadasResueltas = Coordenadas(
                        latitud = alternativa.latitud,
                        longitud = alternativa.longitud
                    ),
                    descripcion = alternativa.ubicacion
                )
                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.EXITO,
                        lugarCreado = lugar,
                        guardando = false
                    )
                }
            } catch (sesion: SessionNotActiveException) {
                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.FORMULARIO,
                        guardando = false,
                        mensajeError = MSG_SESION
                    )
                }
            } catch (usuario: UserNotFoundException) {
                _uiState.update {
                    it.copy(guardando = false, mensajeError = MSG_USUARIO_NO_REGISTRADO)
                }
            } catch (toponimo: ToponymNotFoundException) {
                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.RESULTADOS,
                        guardando = false,
                        mensajeError = MSG_TOPONIMO_NO_ENCONTRADO
                    )
                }
            } catch (conexion: NoConnectionException) {
                _uiState.update {
                    it.copy(guardando = false, mensajeError = MSG_SIN_CONEXION)
                }
            } catch (pendiente: NotImplementedError) {
                _uiState.update {
                    it.copy(guardando = false, mensajeError = MSG_GUARDADO_NO_DISPONIBLE)
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(guardando = false, mensajeError = MSG_ERROR_GENERICO)
                }
            }
        }
    }

    /** Volver a las alternativas (previsualización → resultados). */
    fun volverAAlternativas() {
        _uiState.update { it.copy(paso = PasoAltaToponimo.RESULTADOS, mensajeError = null) }
    }

    // ---------- Paso 3: éxito ----------

    /** Reinicia el flujo para dar de alta otro lugar. */
    fun reiniciar() {
        _uiState.value = AltaToponimoUiState()
    }

    /**
     * Construye la consulta completa para el geocodificador combinando
     * topónimo + municipio + provincia (si se rellenan).
     */
    private fun construirConsulta(estado: AltaToponimoUiState): String {
        val partes = mutableListOf(estado.toponimo.trim())
        if (estado.municipio.isNotBlank()) partes.add(estado.municipio.trim())
        if (estado.provincia.isNotBlank() && !estado.provincia.equals(estado.municipio, ignoreCase = true)) {
            partes.add(estado.provincia.trim())
        }
        return partes.joinToString(", ")
    }

    /** Fábrica: inyecta servicio (Facade), repo de sesión y geocodificador. */
    class Factory(
        private val lugarInteresServicio: LugarInteresServicio,
        private val autenticacionRepo: AutenticacionRepo,
        private val geocodificadorRepo: GeocodificadorRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AltaToponimoViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return AltaToponimoViewModel(
                lugarInteresServicio, autenticacionRepo, geocodificadorRepo
            ) as T
        }
    }
}
