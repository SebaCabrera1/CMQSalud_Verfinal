package cl.cmqsalud.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO de auditoría. Es un historial: solo se LEE y se AGREGA. No hay update ni
 * delete a propósito, para que los registros no se puedan alterar (trazabilidad).
 */
@Dao
interface RegistroAuditoriaDao {

    // Más reciente primero: el id crece con cada registro. Al ser un Flow, la pantalla se actualiza sola.
    @Query("SELECT * FROM auditoria ORDER BY id DESC")
    fun observarTodos(): Flow<List<RegistroAuditoriaEntity>>

    // `suspend`: se llama desde una corrutina para no bloquear la interfaz.
    @Insert
    suspend fun insertar(registro: RegistroAuditoriaEntity): Long
}
