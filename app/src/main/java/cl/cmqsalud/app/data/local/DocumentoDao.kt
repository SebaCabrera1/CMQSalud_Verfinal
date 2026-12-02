package cl.cmqsalud.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) de documentos: define QUÉ operaciones se pueden
 * hacer sobre la tabla "documentos". Es solo una interfaz; Room genera el
 * código SQL real en tiempo de compilación (gracias a KSP).
 */
@Dao
interface DocumentoDao {

    // READ reactivo: cada vez que la tabla cambia, este Flow emite la
    // lista completa de nuevo. Es lo que alimenta a Compose.
    // No es `suspend` porque un Flow ya es asíncrono por naturaleza.
    @Query("SELECT * FROM documentos ORDER BY id DESC")
    fun observarTodos(): Flow<List<DocumentoEntity>>

    // Lectura puntual de un documento (devuelve null si el id no existe).
    // `suspend`: se llama desde una corrutina para no bloquear la interfaz.
    @Query("SELECT * FROM documentos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): DocumentoEntity?

    // CREATE — Room asigna el id y devuelve la fila insertada.
    @Insert
    suspend fun insertar(documento: DocumentoEntity): Long

    // UPDATE parcial: solo tocamos el estado (RF03 — aprobar/rechazar).
    @Query("UPDATE documentos SET estado = :nuevoEstado WHERE id = :id")
    suspend fun actualizarEstado(id: Int, nuevoEstado: String)

    // UPDATE de la revisión completa: estado + comentario opcional del revisor.
    @Query("UPDATE documentos SET estado = :nuevoEstado, comentarioRevision = :comentarioRevision WHERE id = :id")
    suspend fun resolver(id: Int, nuevoEstado: String, comentarioRevision: String)
}
