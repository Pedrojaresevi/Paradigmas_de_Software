package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.excepciones.ToponymNotFoundException
import com.example.paradigmasdesoftware.excepciones.UserNotFoundException
import com.example.paradigmasdesoftware.modelo.LugarInteres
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
 * ([AltaToponimoUiState]) y delega la lógica en [LugarInteresServicio]
 * (SUT) y el geocodificador para la búsqueda (Paso 1→2).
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
        _uiState.update { it.copy(provincia = nuevaProvincia, mensajeError = null) }
    }

    fun onMunicipioChange(nuevoMunicipio: String) {
        _uiState.update { it.copy(municipio = nuevoMunicipio, mensajeError = null) }
    }

    /**
     * Paso 1 → 2: busca el topónimo en el geocodificador (Mapbox).
     * Si hay coincidencia exacta → previsualización (Paso 2 alt).
     * Si no hay coincidencia exacta → muestra alternativas (Resultados).
     * Si el geocodificador no devuelve nada → ToponymNotFoundException.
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
                val consulta = construirConsulta(estado)
                val coordenadas = geocodificadorRepo.geocodificar(consulta)
                    ?: throw ToponymNotFoundException()

                // Coincidencia exacta → previsualización directa
                val alternativa = AlternativaToponimo(
                    nombre = estado.toponimo.trim(),
                    ubicacion = "", // se llenaría con reverse geocoding si hace falta
                    descripcion = "",
                    latitud = coordenadas.latitud,
                    longitud = coordenadas.longitud
                )
                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.PREVISUALIZACION,
                        alternativaSeleccionada = alternativa,
                        cargando = false
                    )
                }
            } catch (toponym: ToponymNotFoundException) {
                // Sin resultados → intentamos buscar sugerencias (búsqueda más amplia)
                // En Mapbox el límite=1 no da alternativas; para el demo usamos
                // la búsqueda exacta: si falla, mostramos error + alternativas vacías.
                _uiState.update {
                    it.copy(
                        paso = PasoAltaToponimo.RESULTADOS,
                        alternativas = emptyList(),
                        cargando = false,
                        mensajeError = MSG_TOPONIMO_NO_ENCONTRADO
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

    // ---------- Paso 2: lista de alternativas ----------

    /** Usuario toca una alternativa → la selecciona y avanza a previsualización. */
    fun seleccionarAlternativa(indice: Int) {
        val estado = _uiState.value
        if (indice in estado.alternativas.indices) {
            _uiState.update {
                it.copy(
                    indiceSeleccionado = indice,
                    alternativaSeleccionada = estado.alternativas[indice],
                    paso = PasoAltaToponimo.PREVISUALIZACION,
                    mensajeError = null
                )
            }
        }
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
                val lugar = lugarInteresServicio.darAltaPorToponimo(
                    emailUsuario = autenticacionRepo.obtenerUsuarioActual()?.email ?: "",
                    toponimo = alternativa.nombre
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
                        alternativas = emptyList(),
                        guardando = false,
                        mensajeError = MSG_TOPONIMO_NO_ENCONTRADO
                    )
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

    // ---------- Utilidades ----------

    /**
     * Construye la consulta completa para el geocodificador combinando
     * topónimo + provincia + municipio (si se rellenan).
     */
    private fun construirConsulta(estado: AltaToponimoUiState): String {
        val partes = mutableListOf(estado.toponimo.trim())
        if (estado.municipio.isNotBlank()) partes.add(estado.municipio.trim())
        else if (estado.provincia.isNotBlank()) partes.add(estado.provincia.trim())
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
