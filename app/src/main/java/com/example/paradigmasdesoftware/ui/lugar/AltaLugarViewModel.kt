package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel del flujo de alta de un lugar de interés por coordenadas (HU06).
 *
 * Patrón MVVM: traduce las excepciones del dominio a estado de UI
 * ([AltaLugarUiState]) y delega todas las reglas de negocio en
 * [LugarInteresServicio] (SUT). La vista no valida nada por su cuenta más
 * allá del formato numérico, que solo sirve para pintar el error antes de
 * llegar al servicio.
 */
class AltaLugarViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo
) : ViewModel() {

    companion object {
        const val MSG_LATITUD = "Introduce una latitud entre −90 y 90."
        const val MSG_LONGITUD = "La longitud debe estar entre −180 y 180."
        const val MSG_NOMBRE = "El nombre es obligatorio."
        const val MSG_SESION = "Debes iniciar sesión para guardar un lugar."
        const val MSG_GUARDADO_NO_DISPONIBLE =
            "El guardado real aún no está disponible: el repositorio sigue en fase roja."
        const val MSG_ERROR_GENERICO = "No se ha podido guardar el lugar. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow(AltaLugarUiState())
    val uiState: StateFlow<AltaLugarUiState> = _uiState.asStateFlow()

    // ---------- Eventos de la vista (Paso 1) ----------

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(nombre = nuevoNombre, errorNombre = null, errorGeneral = null)
        }
    }

    fun onDescripcionChange(nuevaDescripcion: String) {
        _uiState.update { it.copy(descripcion = nuevaDescripcion, errorGeneral = null) }
    }

    fun onLatitudChange(nuevaLatitud: String) {
        _uiState.update {
            it.copy(latitud = nuevaLatitud, errorLatitud = null, errorGeneral = null)
        }
    }

    fun onLongitudChange(nuevaLongitud: String) {
        _uiState.update {
            it.copy(longitud = nuevaLongitud, errorLongitud = null, errorGeneral = null)
        }
    }

    /**
     * Paso 1 → 2: comprueba el formato local (número legible y dentro de rango)
     * para poder pintar los errores de campo del diseño "Validación de
     * coordenadas". La validación autoritativa sigue siendo la del servicio.
     */
    fun previsualizar() {
        val estado = _uiState.value
        val errorLatitud = coordenadaConError(estado.latitud, -90.0, 90.0, MSG_LATITUD)
        val errorLongitud = coordenadaConError(estado.longitud, -180.0, 180.0, MSG_LONGITUD)
        val errorNombre = if (estado.nombre.isBlank()) MSG_NOMBRE else null

        if (errorNombre != null || errorLatitud != null || errorLongitud != null) {
            _uiState.update {
                it.copy(
                    paso = PasoAltaLugar.FORMULARIO,
                    errorNombre = errorNombre,
                    errorLatitud = errorLatitud,
                    errorLongitud = errorLongitud,
                    errorGeneral = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                paso = PasoAltaLugar.PREVISUALIZACION,
                errorNombre = null,
                errorLatitud = null,
                errorLongitud = null,
                errorGeneral = null
            )
        }
    }

    /** Paso 2 → 1: vuelve al formulario conservando los datos introducidos. */
    fun volverAlFormulario() {
        _uiState.update { it.copy(paso = PasoAltaLugar.FORMULARIO, errorGeneral = null) }
    }

    /** Paso 2 → 3: pide el alta al servicio (SUT) y traduce el resultado. */
    fun confirmar() {
        val estado = _uiState.value
        if (estado.guardando) return

        _uiState.update { it.copy(guardando = true, errorGeneral = null) }

        viewModelScope.launch {
            try {
                val lugar = lugarInteresServicio.darAltaPorCoordenadas(
                    emailUsuario = autenticacionRepo.obtenerUsuarioActual()?.email ?: "",
                    nombre = estado.nombre.trim(),
                    latitud = estado.latitud.toDouble(),
                    longitud = estado.longitud.toDouble(),
                    descripcion = estado.descripcion.trim()
                )
                _uiState.update {
                    it.copy(
                        paso = PasoAltaLugar.EXITO,
                        lugarCreado = lugar,
                        guardando = false
                    )
                }
            } catch (sesion: SessionNotActiveException) {
                _uiState.update {
                    it.copy(
                        paso = PasoAltaLugar.FORMULARIO,
                        guardando = false,
                        errorGeneral = MSG_SESION
                    )
                }
            } catch (coordenadas: InvalidCoordinatesException) {
                _uiState.update {
                    it.copy(
                        paso = PasoAltaLugar.FORMULARIO,
                        guardando = false,
                        errorLatitud = MSG_LATITUD,
                        errorLongitud = MSG_LONGITUD
                    )
                }
            } catch (pendiente: NotImplementedError) {
                // Fase roja: el repositorio real todavía no está implementado.
                // Se evita cerrar la app mientras la verde sigue avanzando.
                _uiState.update {
                    it.copy(guardando = false, errorGeneral = MSG_GUARDADO_NO_DISPONIBLE)
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(guardando = false, errorGeneral = MSG_ERROR_GENERICO)
                }
            }
        }
    }

    /** Paso 3 → inicio: limpia el formulario para dar de alta otro lugar. */
    fun reiniciar() {
        _uiState.value = AltaLugarUiState()
    }

    private fun coordenadaConError(
        valor: String,
        minimo: Double,
        maximo: Double,
        mensaje: String
    ): String? {
        val numero = valor.trim().toDoubleOrNull() ?: return mensaje
        return if (numero < minimo || numero > maximo) mensaje else null
    }

    /** Fábrica: inyecta el servicio (Facade) y el repositorio de sesión. */
    class Factory(
        private val lugarInteresServicio: LugarInteresServicio,
        private val autenticacionRepo: AutenticacionRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AltaLugarViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return AltaLugarViewModel(lugarInteresServicio, autenticacionRepo) as T
        }
    }
}
