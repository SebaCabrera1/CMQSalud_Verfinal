package cl.cmqsalud.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.cmqsalud.app.data.local.CmqSaludDatabase
import cl.cmqsalud.app.data.repository.AuditoriaRepository
import cl.cmqsalud.app.model.RegistroAuditoria
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * RF06 — Mantiene el historial de auditoría, ahora guardado en Room (no se pierde al cerrar la app).
 * Se instancia una sola vez a nivel de NavHost y se comparte con las pantallas que generan
 * acciones trazables (login, subir documento, validar, etc.).
 *
 * AndroidViewModel (como DocumentosViewModel): necesita el Application para abrir la base de datos.
 */
class AuditoriaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AuditoriaRepository

    // Historial como StateFlow para observarlo con collectAsStateWithLifecycle(); más reciente primero.
    val registros: StateFlow<List<RegistroAuditoria>>

    init {
        val dao = CmqSaludDatabase.getInstance(application).auditoriaDao()
        repository = AuditoriaRepository(dao)
        registros = repository.registros.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    /**
     * RF06/RF11 — Agrega un registro (quién, qué, sobre qué) con la fecha y hora actuales.
     * Lo llaman otras pantallas vía callbacks desde CmqSaludNavHost. La escritura va en una
     * corrutina porque accede a disco.
     */
    fun registrar(usuario: String, accion: String, entidadAfectada: String) {
        viewModelScope.launch {
            repository.registrar(usuario, accion, entidadAfectada)
        }
    }
}
