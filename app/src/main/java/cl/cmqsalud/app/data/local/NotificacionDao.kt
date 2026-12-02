package cl.cmqsalud.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** DAO de notificaciones: leer (reactivo), agregar y marcar como leída. */
@Dao
interface NotificacionDao {

    // Más reciente primero. Al ser un Flow, la bandeja y el contador se actualizan solos.
    @Query("SELECT * FROM notificaciones ORDER BY id DESC")
    fun observarTodas(): Flow<List<NotificacionEntity>>

    @Insert
    suspend fun insertar(notificacion: NotificacionEntity): Long

    // UPDATE parcial: solo cambia la columna `leida` de esa notificación.
    @Query("UPDATE notificaciones SET leida = 1 WHERE id = :id")
    suspend fun marcarComoLeida(id: Int)
}
