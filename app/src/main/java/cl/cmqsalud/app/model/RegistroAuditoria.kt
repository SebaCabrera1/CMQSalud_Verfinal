package cl.cmqsalud.app.model

/**
 * RF06 — Registro de auditoría de una acción sobre una entidad del sistema.
 * Corresponde a la entidad REGISTRO_AUDITORIA del modelo relacional preliminar.
 * Responde a las tres preguntas de auditoría: quién, qué y cuándo.
 */
data class RegistroAuditoria(
    val id: Int,
    val usuario: String,         // quién hizo la acción (nombre)
    val accion: String,          // qué hizo, ej.: "Subió documento"
    val entidadAfectada: String, // sobre qué, ej.: "Certificado"
    val fechaHora: String        // cuándo, formato dd/MM/yyyy HH:mm
)
