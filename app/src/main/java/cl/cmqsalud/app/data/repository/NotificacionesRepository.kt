package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.NotificacionDao
import cl.cmqsalud.app.data.local.NotificacionEntity
import cl.cmqsalud.app.model.Notificacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * RF08 — Aísla al ViewModel de Room para las notificaciones. Recibe el DAO por
 * constructor, así en las pruebas se usa un DAO falso en memoria.
 */
class NotificacionesRepository(private val dao: NotificacionDao) {

    // Todas las notificaciones (de todos los usuarios), más reciente primero.
    // El filtro por usuario lo hace una función pura (notificacionesDe) en la capa de modelo.
    val notificaciones: Flow<List<Notificacion>> =
        dao.observarTodas().map { lista -> lista.map { it.aNotificacion() } }

    /** Crea una notificación no leída para [destinatarioId]. La fecha se puede entregar (pruebas). */
    suspend fun notificar(
        destinatarioId: Int,
        mensaje: String,
        fecha: String = LocalDate.now().toString()
    ) {
        dao.insertar(
            NotificacionEntity(mensaje = mensaje, fecha = fecha, destinatarioId = destinatarioId)
        )
    }

    /** Marca como leída solo la notificación con ese id. */
    suspend fun marcarComoLeida(id: Int) = dao.marcarComoLeida(id)
}

// Conversión Entity (base de datos) -> Notificacion (dominio); solo el Repository la conoce.
private fun NotificacionEntity.aNotificacion() = Notificacion(
    id = id,
    mensaje = mensaje,
    fecha = fecha,
    leida = leida,
    destinatarioId = destinatarioId
)
