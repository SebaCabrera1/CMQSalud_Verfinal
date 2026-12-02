package cl.cmqsalud.app.model

/**
 * RF05 — Modelo de datos para una solicitud generada por un funcionario
 * (permiso, certificado médico, capacitación, etc.) y revisada por su jefatura.
 * Corresponde a la entidad SOLICITUD del modelo relacional preliminar.
 */
data class Solicitud(
    val id: Int,
    val nombreFuncionario: String, // quién la solicita
    val tipo: String,              // ej.: "Permiso administrativo"
    val fecha: String,
    val estado: String, // "Pendiente", "Aprobada" o "Rechazada"
    // Comentario OPCIONAL de la Jefatura al aprobar o rechazar ("" = sin comentario).
    val comentarioRevision: String = ""
)

/** Regla de negocio: la API puede enviar "pendiente", "APROBADA", null... La app solo conoce 3 estados. */
fun normalizarEstado(estado: String?): String = when (estado?.trim()?.lowercase()) {
    "aprobada" -> "Aprobada"
    "rechazada" -> "Rechazada"
    else -> "Pendiente" // desconocido o ausente: queda pendiente de revisión (opción segura)
}

/** Regla de negocio: solo una solicitud pendiente puede aprobarse o rechazarse. */
fun Solicitud.puedeResolverse(): Boolean = estado == "Pendiente"

fun List<Solicitud>.contarPendientes(): Int = count { it.puedeResolverse() }
