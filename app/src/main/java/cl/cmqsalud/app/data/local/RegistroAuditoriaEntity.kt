package cl.cmqsalud.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * RF06 — Versión persistente de RegistroAuditoria: lo que Room guarda en SQLite.
 * Cada propiedad es una columna de la tabla "auditoria". Responde quién, qué y cuándo.
 */
@Entity(tableName = "auditoria")
data class RegistroAuditoriaEntity(
    // Clave primaria autogenerada por Room (por eso el valor por defecto 0).
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val usuario: String,         // quién
    val accion: String,          // qué hizo
    val entidadAfectada: String, // sobre qué
    val fechaHora: String        // cuándo (dd/MM/yyyy HH:mm)
)
