package com.example.paradigmasdesoftware.ui.lugar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.paradigmasdesoftware.excepciones.InvalidCoordinatesException
import com.example.paradigmasdesoftware.excepciones.InvalidPlaceDataException
import com.example.paradigmasdesoftware.excepciones.NoConnectionException
import com.example.paradigmasdesoftware.excepciones.SessionNotActiveException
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
 * ViewModel del flujo de alta por clic en el mapa (HU11).
 *
 * Patrón MVVM: valida el formulario, coordina los pasos del diseño y delega la
 * persistencia en [LugarInteresServicio] (Facade) con el email de la sesión
 * real (Repository). Las excepciones de dominio se traducen aquí a mensajes
 * de UI; la vista solo dibuja [AltaLugarClicMapaUiState].
 *
 * Nota de integración: la sesión se consulta en [AutenticacionRepo] para que
 * cuando it-01 traiga su AutenticacionServicio real solo haya que cambiar la
 * inyección en MainActivity, sin tocar esta clase ni la vista.
 */
class AltaLugarClicMapaViewModel(
    private val lugarInteresServicio: LugarInteresServicio,
    private val autenticacionRepo: AutenticacionRepo,
    private val geocodificadorRepo: GeocodificadorRepo
) : ViewModel() {

    companion object {
        const val MSG_NOMBRE_OBLIGATORIO = "El nombre es obligatorio."
        const val MSG_SESION = "Debes iniciar sesión para continuar."
        const val MSG_SIN_CONEXION =
            "No hay conexión con la base de datos. Inténtalo de nuevo."
        const val MSG_COORDENADAS = "Las coordenadas del mapa no son válidas."
        const val MSG_SIN_UBICACION = "No se ha podido obtener tu ubicación."
        const val MSG_ZONA_NO_ENCONTRADA = "No se ha encontrado ninguna zona con ese nombre."
        const val MSG_ERROR_GENERICO = "Se ha producido un error. Inténtalo de nuevo."
    }

    private val _uiState = MutableStateFlow(AltaLugarClicMapaUiState())
    val uiState: StateFlow<AltaLugarClicMapaUiState> = _uiState.asStateFlow()

    // ------------------------------------------------------------------
    // Paso 1: elegir el método de alta
    // ------------------------------------------------------------------

    /** «Continuar con el mapa»: pasa a marcar la ubicación en el mapa. */
    fun onContinuarConMapa() {
        _uiState.update {
            it.copy(
                paso = PasoAltaClicMapa.SELECCIONAR_UBICACION,
                coordenadas = null,
                mensajeError = null
            )
        }
    }

    /** Cancela el flujo y vuelve al inicio (la vista navega). */
    fun reiniciar() {
        _uiState.value = AltaLugarClicMapaUiState()
    }

    // ------------------------------------------------------------------
    // Pasos 2 y 3: mapa
    // ------------------------------------------------------------------

    /**
     * Toque sobre el mapa (HU11): en el paso de selección marca el punto y
     * avanza al de ajuste; en el paso de ajuste recoloca el marcador tocando
     * otro punto del mapa (tal y como indica el aviso del diseño).
     */
    fun onMapaClic(latitud: Double, longitud: Double) {
        val punto = Coordenadas(latitud = latitud, longitud = longitud)
        _uiState.update { estado ->
            when (estado.paso) {
                PasoAltaClicMapa.SELECCIONAR_UBICACION -> estado.copy(
                    coordenadas = punto,
                    paso = PasoAltaClicMapa.AJUSTAR_UBICACION,
                    mensajeError = null
                )

                PasoAltaClicMapa.AJUSTAR_UBICACION -> estado.copy(
                    coordenadas = punto,
                    mensajeError = null
                )

                else -> estado
            }
        }
    }

    /** «Confirmar ubicación»: pasa al formulario de datos. */
    fun onConfirmarUbicacion() {
        _uiState.update {
            if (it.coordenadas == null) {
                it.copy(mensajeError = MSG_COORDENADAS)
            } else {
                it.copy(paso = PasoAltaClicMapa.COMPLETAR_DATOS, mensajeError = null)
            }
        }
    }

    /** «Volver a colocar el marcador» o «Cambiar»: vuelve al paso de toque. */
    fun onVolverAColocar() {
        _uiState.update {
            it.copy(paso = PasoAltaClicMapa.SELECCIONAR_UBICACION, mensajeError = null)
        }
    }

    /** «Cambiar» (datos): vuelve al paso de ajuste con el marcador actual. */
    fun onCambiarUbicacion() {
        _uiState.update {
            if (it.coordenadas == null) {
                it.copy(paso = PasoAltaClicMapa.SELECCIONAR_UBICACION, mensajeError = null)
            } else {
                it.copy(paso = PasoAltaClicMapa.AJUSTAR_UBICACION, mensajeError = null)
            }
        }
    }

    /**
     * Barra de búsqueda del mapa: resuelve la zona con geocodificación real
     * y mueve la cámara al primer resultado.
     */
    fun onBuscarZona(texto: String) {
        val consulta = texto.trim()
        if (consulta.isEmpty()) return
        viewModelScope.launch {
            try {
                val resultado = geocodificadorRepo.geocodificar(consulta)
                if (resultado == null) {
                    _uiState.update { it.copy(mensajeError = MSG_ZONA_NO_ENCONTRADA) }
                } else {
                    _uiState.update {
                        it.copy(
                            centroMapa = resultado,
                            solicitudCamara = it.solicitudCamara + 1,
                            mensajeError = null
                        )
                    }
                }
            } catch (error: Exception) {
                _uiState.update { it.copy(mensajeError = traducirError(error)) }
            }
        }
    }

    /** Botón «Ubicación actual»: centra la cámara en las coordenadas dadas. */
    fun onCentrarEnUbicacion(coordendas: Coordenadas) {
        _uiState.update {
            it.copy(
                centroMapa = coordendas,
                solicitudCamara = it.solicitudCamara + 1,
                mensajeError = null
            )
        }
    }

    /** La ubicación del dispositivo no está disponible (permiso denegado). */
    fun onSinUbicacionActual() {
        _uiState.update { it.copy(mensajeError = MSG_SIN_UBICACION) }
    }

    // ------------------------------------------------------------------
    // Paso 4: completar los datos
    // ------------------------------------------------------------------

    fun onNombreChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(nombre = nuevoNombre, errorNombre = null, mensajeError = null)
        }
    }

    fun onDescripcionChange(nuevaDescripcion: String) {
        _uiState.update { it.copy(descripcion = nuevaDescripcion, mensajeError = null) }
    }

    /** «Crear lugar»: valida el formulario y da de alta el lugar (HU11). */
    fun onCrearLugar() {
        val estado = _uiState.value
        val coordenadas = estado.coordenadas

        if (estado.nombre.isBlank()) {
            _uiState.update { it.copy(errorNombre = MSG_NOMBRE_OBLIGATORIO) }
            return
        }
        if (coordenadas == null) {
            _uiState.update { it.copy(mensajeError = MSG_COORDENADAS) }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeError = null, errorNombre = null) }
        viewModelScope.launch {
            try {
                val email = autenticacionRepo.obtenerUsuarioActual()?.email
                if (email == null) {
                    _uiState.update {
                        it.copy(cargando = false, mensajeError = MSG_SESION)
                    }
                    return@launch
                }

                val lugar = lugarInteresServicio.darAltaPorClicMapa(
                    emailUsuario = email,
                    nombre = estado.nombre.trim(),
                    latitud = coordenadas.latitud,
                    longitud = coordenadas.longitud,
                    descripcion = estado.descripcion.trim()
                )
                _uiState.update {
                    it.copy(
                        cargando = false,
                        paso = PasoAltaClicMapa.EXITO,
                        lugarCreado = lugar
                    )
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(cargando = false, mensajeError = traducirError(error))
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Traducción de excepciones de dominio a mensajes de UI
    // ------------------------------------------------------------------

    private fun traducirError(error: Exception): String = when (error) {
        is NoConnectionException -> MSG_SIN_CONEXION
        is SessionNotActiveException -> MSG_SESION
        is InvalidCoordinatesException -> MSG_COORDENADAS
        is InvalidPlaceDataException -> MSG_NOMBRE_OBLIGATORIO
        else -> MSG_ERROR_GENERICO
    }

    /** Fábrica: inyecta el servicio (Facade) y los repositorios (Repository). */
    class Factory(
        private val lugarInteresServicio: LugarInteresServicio,
        private val autenticacionRepo: AutenticacionRepo,
        private val geocodificadorRepo: GeocodificadorRepo
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AltaLugarClicMapaViewModel::class.java)) {
                "Clase de ViewModel desconocida: ${modelClass.name}"
            }
            return AltaLugarClicMapaViewModel(
                lugarInteresServicio = lugarInteresServicio,
                autenticacionRepo = autenticacionRepo,
                geocodificadorRepo = geocodificadorRepo
            ) as T
        }
    }
}
