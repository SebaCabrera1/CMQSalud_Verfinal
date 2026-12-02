package cl.cmqsalud.app.model

/**
 * RF10 — Capacitación registrada por un funcionario, pendiente de validación.
 * Corresponde a la entidad CAPACITACION del modelo relacional preliminar.
 *
 * Es una `data class` simple (solo datos, sin lógica): forma parte de la capa
 * "Modelo" de MVVM. La pantalla y el ViewModel la usan, pero ella no conoce a ninguno.
 */
data class Capacitacion(
    val id: Int,                 // identificador correlativo dentro de la lista
    val nombreCurso: String,     // nombre del curso (obligatorio al registrar)
    val horas: Int,              // duración en horas; el ViewModel exige que sea > 0
    val estadoValidacion: String // "Pendiente", "Validada", "Rechazada"
)
