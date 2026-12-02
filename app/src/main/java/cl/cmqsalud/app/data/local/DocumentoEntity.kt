package cl.cmqsalud.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * RF02 — Versión persistente de Documento: lo que Room guarda en SQLite.
 * Es una clase aparte del modelo de dominio (Documento) para que la UI y
 * el ViewModel no dependan directamente de detalles de la base de datos.
 *
 * Cada propiedad se convierte en una columna de la tabla "documentos".
 */
@Entity(tableName = "documentos")
data class DocumentoEntity(
    // Clave primaria: Room la genera sola al insertar (por eso el valor por defecto 0).
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tipo: String,
    val comentario: String,
    val fecha: String,
    val estado: String,
    // RF02 (recurso nativo: cámara) — la foto se guarda como bytes (BLOB).
    // Room soporta ByteArray de forma nativa, sin convertidores adicionales.
    val foto: ByteArray? = null,
    // Dueño del documento: base del control de acceso en "Mis documentos".
    val propietarioId: Int = 0,
    val propietarioNombre: String = "",
    // Comentario opcional del revisor al aprobar/rechazar ("" = sin comentario).
    val comentarioRevision: String = ""
)
