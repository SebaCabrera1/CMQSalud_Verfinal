package cl.cmqsalud.app.model

/**
 * RF07 — Antecedentes laborales de un funcionario, consultables por RR.HH.
 * Corresponde a la entidad FUNCIONARIO del modelo relacional preliminar.
 * Todos los datos de ejemplo son ficticios (RNF12).
 */
data class Funcionario(
    val id: Int,
    val nombre: String,
    val cargo: String,        // ej.: "Enfermera", "Técnico paramédico"
    val centroSalud: String,  // establecimiento donde trabaja
    val tipoContrato: String, // "Planta", "Contrata" u "Honorarios"
    val fechaIngreso: String  // formato MM/yyyy
)
