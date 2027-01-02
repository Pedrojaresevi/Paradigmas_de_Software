package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
import com.example.paradigmasdesoftware.modelo.LugarInteres
import com.example.paradigmasdesoftware.repositorio.AutenticacionRepo
import com.example.paradigmasdesoftware.servicio.LugarInteresServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de edición de un lugar (HU10).
 *
 * Patrón MVVM: expone [EditarLugarUiState], valida formato local de
 * coordenadas y traduce excepciones del dominio; delega la modificación
 * en [LugarInteresServicio] (SUT).
 */
class EditarLugarViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo
) : ViewModel() {

    companion object {
        const val MSG_NOMBRE_OBLIGATORIO = "El nombre es obligatorio."
        const val MSG_LATITUD = "Introduce una latitud entre −90 y 90."
        const val MSG_LONGITUD = "La longitud debe estar entre −180 y 180."
        const val MSG_SESION = "Debes iniciar sesión para modificar un lugar."
        const val MSG_COORDS_INVALIDAS = "Las coordenadas no son válidas."
        const val MSG_SIN_CONEXION = "No hay conexión con la base de datos. Inténtalo de nuevo."
        const val MSG_GUARDADO_NO_DISPONIBLE =
            "La modificación real aún no está disponible: el repositorio sigue en fase roja."
        const val MSG_ERROR_GENERICO = "No se ha podido guardar la modificación. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow(EditarLugarUiState())
    val uiState: StateFlow<EditarLugarUiState> = _uiState.asStateFlow()

    /** Inicializa el formulario con los datos del lugar a editar. */
    fun inicializar(lugar: LugarInteres) {
        _uiState.update {
            it.copy(
                nombre = lugar.nombre,
                descripcion = lugar.descripcion,
                latitud = lugar.latitud.toString(),
                longitud = lugar.longitud.toString(),
                lugarOriginal = lugar,
                errorNombre = null,
                errorLatitud = null,
                errorLongitud = null,
                mensajeError = null,
                guardando = false,
                lugarGuardado = false,
                paso = PasoEdicion.FORMULARIO
            )
        }
    }

    // ---------- Cambios en campos ----------

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(nombre = nuevoNombre, errorNombre = null, mensajeError = null)
        }
    }

    fun onDescripcionChange(nuevaDescripcion: String) {
        _uiState.update { it.copy(descripcion = nuevaDescripcion, mensajeError = null) }
    }

    fun onLatitudChange(nuevaLatitud: String) {
        val error = coordenadaConError(nuevaLatitud, -90.0, 90.0, MSG_LATITUD)
        _uiState.update {
            it.copy(latitud = nuevaLatitud, errorLatitud = error, mensajeError = null)
        }
    }

    fun onLongitudChange(nuevaLongitud: String) {
        val error = coordenadaConError(nuevaLongitud, -180.0, 180.0, MSG_LONGITUD)
        _uiState.update {
            it.copy(longitud = nuevaLongitud, errorLongitud = error, mensajeError = null)
        }
    }

    // ---------- Navegación entre pasos (HU10) ----------

    /** Valida localmente los campos del Paso 1 y avanza al Paso 2 (Revisión de ubicación). */
    fun revisarUbicacion() {
        val estado = _uiState.value
        val errorNombre = if (estado.nombre.isBlank()) MSG_NOMBRE_OBLIGATORIO else null
        val errorLat = coordenadaConError(estado.latitud, -90.0, 90.0, MSG_LATITUD)
        val errorLon = coordenadaConError(estado.longitud, -180.0, 180.0, MSG_LONGITUD)

        if (errorNombre != null || errorLat != null || errorLon != null) {
            _uiState.update {
                it.copy(
                    errorNombre = errorNombre,
                    errorLatitud = errorLat,
                    errorLongitud = errorLon,
                    mensajeError = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                errorNombre = null,
                errorLatitud = null,
                errorLongitud = null,
                mensajeError = null,
                paso = PasoEdicion.REVISION_UBICACION
            )
        }
    }

    /** Vuelve del Paso 2 (Revisión) al Paso 1 (Formulario) para seguir editando. */
    fun volverAEditar() {
        _uiState.update {
            it.copy(
                paso = PasoEdicion.FORMULARIO,
                mensajeError = null
            )
        }
    }

    /** Guarda los cambios (llama al servicio SUT) y pasa al Paso 3 (Éxito). */
    fun guardar() {
        val estado = _uiState.value
        if (!estado.formularioValido) return

        _uiState.update { it.copy(guardando = true, mensajeError = null) }

        viewModelScope.launch {
            try {
                val lugarActualizado = estado.lugarOriginal!!.copy(
                    nombre = estado.nombre.trim(),
                    descripcion = estado.descripcion,
                    latitud = estado.latitud.trim().toDouble(),
                    longitud = estado.longitud.trim().toDouble()
                )
                lugarInteresServicio.modificarLugar(lugarActualizado)

                _uiState.update {
                    it.copy(
                        guardando = false,
                        lugarGuardado = true,
                        paso = PasoEdicion.EXITO
                    )
                }
            } catch (sesion: SessionNotActiveException) {
                _uiState.update {
                    it.copy(guardando = false, mensajeError = MSG_SESION)
                }
            } catch (coords: InvalidCoordinatesException) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        errorLatitud = MSG_LATITUD,
                        errorLongitud = MSG_LONGITUD,
                        mensajeError = MSG_COORDS_INVALIDAS
                    )
                }
            } catch (conexion: NoConnectionException) {
                _uiState.update { it.copy(guardando = false, mensajeError = MSG_SIN_CONEXION) }
            } catch (pendiente: NotImplementedError) {
                _uiState.update { it.copy(guardando = false, mensajeError = MSG_GUARDADO_NO_DISPONIBLE) }
            } catch (error: Exception) {
                _uiState.update { it.copy(guardando = false, mensajeError = MSG_ERROR_GENERICO) }
            }
        }
    }

    /** Valida una coordenada localmente para feedback inmediato en UI. */
    private fun coordenadaConError(valor: String, min: Double, max: Double, msg: String): String? {
        val n = valor.trim().toDoubleOrNull() ?: return msg
        return if (n < min || n > max) msg else null
    }

    /** Fábrica: inyecta servicio (Facade) y repo de sesión. */
    class Factory(
        private val lugarInteresServicio: LugarInteresServicio,
        private val autenticacionRepo: AutenticacionRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(EditarLugarViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return EditarLugarViewModel(lugarInteresServicio, autenticacionRepo) as T
        }
    }
}
