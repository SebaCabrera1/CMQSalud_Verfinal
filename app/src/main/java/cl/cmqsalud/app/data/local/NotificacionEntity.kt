package cl.cmqsalud.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * RF08 — Versión persistente de Notificacion: lo que Room guarda en la tabla "notificaciones".
 * `destinatarioId` indica a quién le llega; cada usuario solo ve las suyas.
 */
@Entity(tableName = "notificaciones")
data class NotificacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mensaje: String,
    val fecha: String,
    val leida: Boolean = false,
    val destinatarioId: Int = 0
)
