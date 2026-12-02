package cl.cmqsalud.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.cmqsalud.app.data.local.CmqSaludDatabase
import cl.cmqsalud.app.data.repository.NotificacionesRepository
import cl.cmqsalud.app.model.Notificacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * RF08 — Notificaciones guardadas en Room (no se pierden al cerrar la app).
 * Se instancia una sola vez a nivel de NavHost y se alimenta cuando ocurre algo
 * que una persona debe saber (documento validado, documento nuevo por revisar).
 *
 * AndroidViewModel: necesita el Application para abrir la base de datos.
 */
class NotificacionesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotificacionesRepository

    // Todas las notificaciones como StateFlow; cada pantalla filtra las suyas con notificacionesDe().
    val notificaciones: StateFlow<List<Notificacion>>

    init {
        val dao = CmqSaludDatabase.getInstance(application).notificacionDao()
        repository = NotificacionesRepository(dao)
        notificaciones = repository.notificaciones.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    /** Crea una notificación para un usuario (la escritura va en una corrutina: accede a disco). */
    fun notificar(destinatarioId: Int, mensaje: String) {
        viewModelScope.launch { repository.notificar(destinatarioId, mensaje) }
    }

    /** Marca como leída solo la notificación con ese id. */
    fun marcarComoLeida(id: Int) {
        viewModelScope.launch { repository.marcarComoLeida(id) }
    }
}
