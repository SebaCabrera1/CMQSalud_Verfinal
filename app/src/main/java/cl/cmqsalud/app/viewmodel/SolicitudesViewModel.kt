package cl.cmqsalud.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.cmqsalud.app.data.repository.SolicitudesRepository
import cl.cmqsalud.app.data.repository.SolicitudesRepositoryImpl
import cl.cmqsalud.app.model.Solicitud
import cl.cmqsalud.app.model.puedeResolverse
import cl.cmqsalud.app.model.validarComentarioRevision
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Los 3 estados de la pantalla: Cargando -> Datos | Error. */
sealed interface SolicitudesUiState {
    data object Cargando : SolicitudesUiState
    data class Datos(val solicitudes: List<Solicitud>) : SolicitudesUiState
    data class Error(val mensaje: String) : SolicitudesUiState
}

/**
 * RF05 — ViewModel de la bandeja de solicitudes.
 * Pide las solicitudes a la API (vía repositorio) y expone el estado como StateFlow.
 * Aprobar/rechazar se aplica localmente sobre lo recibido (la API de la actividad es solo GET).
 */
class SolicitudesViewModel(
    private val repository: SolicitudesRepository = SolicitudesRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<SolicitudesUiState>(SolicitudesUiState.Cargando)
    val uiState: StateFlow<SolicitudesUiState> = _uiState.asStateFlow()

    init {
        cargarSolicitudes()
    }

    /** También sirve para el botón "Reintentar" de la pantalla de error. */
    fun cargarSolicitudes() {
        _uiState.value = SolicitudesUiState.Cargando
        viewModelScope.launch {
            _uiState.value = try {
                SolicitudesUiState.Datos(repository.obtenerSolicitudes())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SolicitudesUiState.Error("No se pudieron cargar las solicitudes. Revisa tu conexión e inténtalo de nuevo.")
            }
        }
    }

    // RF06 — onRegistrado entrega la solicitud ya actualizada para la auditoría.
    // [comentario] es OPCIONAL: vacío = sin comentario; si supera el máximo no se cambia nada.
    fun aprobarSolicitud(id: Int, comentario: String = "", onRegistrado: (Solicitud) -> Unit = {}) =
        actualizarEstado(id, "Aprobada", comentario, onRegistrado)

    fun rechazarSolicitud(id: Int, comentario: String = "", onRegistrado: (Solicitud) -> Unit = {}) =
        actualizarEstado(id, "Rechazada", comentario, onRegistrado)

    private fun actualizarEstado(id: Int, nuevoEstado: String, comentario: String, onRegistrado: (Solicitud) -> Unit) {
        if (validarComentarioRevision(comentario) != null) return
        val actual = _uiState.value as? SolicitudesUiState.Datos ?: return
        val objetivo = actual.solicitudes.find { it.id == id } ?: return
        if (!objetivo.puedeResolverse()) return // ya resuelta: no se vuelve a cambiar

        val actualizada = objetivo.copy(estado = nuevoEstado, comentarioRevision = comentario.trim())
        _uiState.update {
            actual.copy(solicitudes = actual.solicitudes.map { if (it.id == id) actualizada else it })
        }
        onRegistrado(actualizada)
    }
}
