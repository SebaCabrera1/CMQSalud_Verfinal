package cl.cmqsalud.app.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.cmqsalud.app.data.local.CmqSaludDatabase
import cl.cmqsalud.app.data.repository.DocumentosRepository
import cl.cmqsalud.app.model.Documento
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.model.documentosPorValidar
import cl.cmqsalud.app.model.puedeSubirDocumentos
import cl.cmqsalud.app.model.validarCamposDocumento
import cl.cmqsalud.app.model.validarComentarioRevision
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.time.LocalDate

/**
 * Estado de la pantalla "Subir documento" + filtros de "Mis documentos".
 * OJO: la lista de documentos YA NO vive aquí (ver `documentos` más abajo):
 * ahora llega desde Room a través del Repository, como StateFlow.
 */
data class DocumentosUiState(
    val tipo: String = "",
    val comentario: String = "",
    val tipoError: String? = null,
    val comentarioError: String? = null,
    // RF02 (recurso nativo: cámara) — foto tomada, pendiente de guardar.
    val fotoCapturada: Bitmap? = null,
    // true mientras se guarda en Room: la UI muestra un loader y bloquea el botón.
    val guardando: Boolean = false,
    val busqueda: String = "",
    val filtroEstado: String = "Todos" // "Todos", "Pendiente", "Aprobado", "Rechazado"
)

// AndroidViewModel en vez de ViewModel: necesitamos un Context (Application)
// para abrir la base de datos Room. Compose crea este ViewModel igual que
// antes, con viewModel() — no hay que tocar el NavHost.
class DocumentosViewModel(application: Application) : AndroidViewModel(application) {

    // El ViewModel habla con el Repository, nunca directamente con Room/SQL.
    private val repository: DocumentosRepository

    // Patrón de estado de MVVM: `uiState` es un estado de Compose (mutableStateOf).
    // La pantalla lo lee y se recompone sola cuando cambia; `private set` impide
    // que la UI lo modifique directamente: solo este ViewModel puede cambiarlo.
    // Ojo: aquí vive solo el estado del FORMULARIO y de los filtros; la lista de documentos viene de Room.
    var uiState by mutableStateOf(DocumentosUiState())
        private set

    // RF02/RF03/RF04 — datos vuelven como Flow desde Room y se convierten en
    // StateFlow para que Compose los pueda observar con collectAsStateWithLifecycle().
    val documentos: StateFlow<List<Documento>>

    // Se ejecuta al crear el ViewModel: arma la cadena BD -> DAO -> Repository -> StateFlow.
    init {
        val dao = CmqSaludDatabase.getInstance(application).documentoDao()
        repository = DocumentosRepository(dao)
        // stateIn convierte el Flow de Room en StateFlow (siempre tiene un valor actual). `viewModelScope` ata la
        // recolección a la vida del ViewModel; WhileSubscribed(5_000) la pausa 5 s después de que nadie observa
        // (ej.: al rotar la pantalla no se reinicia la consulta). initialValue = lista vacía mientras Room responde.
        documentos = repository.documentos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    // --- Eventos de la UI: cada uno actualiza el estado con copy() y limpia el error del campo editado ---
    fun onTipoChange(nuevoTipo: String) {
        uiState = uiState.copy(tipo = nuevoTipo, tipoError = null)
    }

    fun onComentarioChange(nuevoComentario: String) {
        uiState = uiState.copy(comentario = nuevoComentario, comentarioError = null)
    }

    // RF02 (recurso nativo: cámara) — guarda/quita la foto tomada para
    // previsualizarla y adjuntarla al documento cuando se guarde.
    fun onFotoCapturada(bitmap: Bitmap?) {
        uiState = uiState.copy(fotoCapturada = bitmap)
    }

    // Al cerrar sesión se descarta el formulario a medias (tipo, comentario, foto)
    // y los filtros, para que no los herede el siguiente usuario.
    // Los documentos NO se tocan: viven en Room.
    fun limpiarFormulario() {
        uiState = DocumentosUiState()
    }

    fun onBusquedaChange(nuevaBusqueda: String) {
        uiState = uiState.copy(busqueda = nuevaBusqueda)
    }

    fun onFiltroEstadoChange(nuevoFiltro: String) {
        uiState = uiState.copy(filtroEstado = nuevoFiltro)
    }

    // RF04 — búsqueda por tipo + filtro por estado, aplicados sobre la
    // lista que llega desde Room (ya no se guarda una copia filtrada aparte).
    // Es una función (no un campo guardado): recibe la lista de Room y aplica las dos condiciones a la vez.
    fun filtrar(lista: List<Documento>): List<Documento> = lista.filter { doc ->
        val coincideBusqueda = uiState.busqueda.isBlank() ||
            doc.tipo.contains(uiState.busqueda, ignoreCase = true)
        val coincideEstado = uiState.filtroEstado == "Todos" || doc.estado == uiState.filtroEstado
        coincideBusqueda && coincideEstado
    }

    // RF03 — solo lo que el personal administrativo necesita revisar: pendientes que no son del propio validador.
    fun pendientes(lista: List<Documento>, validador: Usuario? = null): List<Documento> =
        documentosPorValidar(lista, validador)

    /**
     * RF02 — Valida y guarda el documento (con foto opcional) en Room.
     */
    // RF06 — onExito entrega el documento creado para que quien llame
    // (la pantalla) pueda registrarlo en el historial de auditoría.
    fun guardarDocumento(usuario: Usuario, onExito: (Documento) -> Unit) {
        // Solo los roles autorizados (Funcionario, Jefatura, Administrativo, RRHH) suben documentos propios (RF02).
        if (!puedeSubirDocumentos(usuario.rol)) return

        val (errorTipo, errorComentario) = validarCamposDocumento(uiState.tipo, uiState.comentario)
        uiState = uiState.copy(tipoError = errorTipo, comentarioError = errorComentario)

        if (errorTipo == null && errorComentario == null) {
            // La foto de la cámara llega como Bitmap; se comprime a JPEG
            // para guardarla como BLOB en Room (Bitmap no es serializable).
            // `?.let` ejecuta el bloque solo si hay foto; `use` cierra el flujo de bytes automáticamente. 80 = calidad JPEG.
            val fotoBytes = uiState.fotoCapturada?.let { bitmap ->
                ByteArrayOutputStream().use { salida ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, salida)
                    salida.toByteArray()
                }
            }

            viewModelScope.launch {
                uiState = uiState.copy(guardando = true)
                // guardar es `suspend` (acceso a disco): por eso se llama dentro de viewModelScope.launch (corrutina),
                // sin bloquear la pantalla. Al terminar se limpia el formulario y se avisa a la UI con onExito.
                val nuevoDocumento = repository.guardar(
                    tipo = uiState.tipo,
                    comentario = uiState.comentario,
                    fecha = LocalDate.now().toString(),
                    foto = fotoBytes,
                    propietarioId = usuario.id,
                    propietarioNombre = usuario.nombre
                )
                uiState = uiState.copy(tipo = "", comentario = "", fotoCapturada = null, guardando = false)
                onExito(nuevoDocumento)
            }
        }
    }

    // RF03 — el personal administrativo valida (aprueba o rechaza) un
    // documento. onRegistrado entrega el documento actualizado (RF06).
    // Actualiza solo el estado en la BD; Room emite la lista nueva y la pantalla se redibuja sola.
    // [comentarioRevision] es OPCIONAL: vacío = sin comentario; si supera el máximo no se guarda nada.
    fun validarDocumento(
        id: Int,
        nuevoEstado: String,
        comentarioRevision: String = "",
        onRegistrado: (Documento) -> Unit = {}
    ) {
        if (validarComentarioRevision(comentarioRevision) != null) return
        viewModelScope.launch {
            repository.actualizarEstado(id, nuevoEstado, comentarioRevision)?.let(onRegistrado)
        }
    }
}
