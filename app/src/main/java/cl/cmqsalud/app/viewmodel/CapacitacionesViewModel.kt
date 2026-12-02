package cl.cmqsalud.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.cmqsalud.app.model.Capacitacion

/**
 * Estado del formulario de capacitaciones (RF10) y de la lista registrada.
 * `horas` es String (no Int) porque es lo que escribe el usuario en el campo de texto;
 * se convierte y valida al registrar. Los campos `...Error` son null cuando no hay error.
 */
data class CapacitacionesUiState(
    val nombreCurso: String = "",
    val horas: String = "",
    val nombreCursoError: String? = null,
    val horasError: String? = null,
    val capacitaciones: List<Capacitacion> = emptyList()
)

/** RF10 — ViewModel del formulario de capacitaciones: valida y agrega a la lista. */
class CapacitacionesViewModel : ViewModel() {

    // Patrón de estado de MVVM: `uiState` es un estado de Compose (mutableStateOf).
    // La pantalla lo lee y se recompone sola cuando cambia; `private set` impide
    // que la UI lo modifique directamente: solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(CapacitacionesUiState())
        private set

    // Al editar un campo se limpia su error, para no mostrar un mensaje ya corregido.
    fun onNombreCursoChange(nuevo: String) {
        uiState = uiState.copy(nombreCurso = nuevo, nombreCursoError = null)
    }

    fun onHorasChange(nuevo: String) {
        uiState = uiState.copy(horas = nuevo, horasError = null)
    }

    /**
     * RF10 — Validación 1: nombre del curso obligatorio.
     * Validación 2: horas debe ser un número mayor que 0.
     */
    fun registrarCapacitacion() {
        val nombreValido = uiState.nombreCurso.isNotBlank()
        // toIntOrNull devuelve null si el texto no es un número (ej.: "ocho"), sin lanzar excepción.
        val horasNum = uiState.horas.toIntOrNull()
        val horasValidas = horasNum != null && horasNum > 0

        uiState = uiState.copy(
            nombreCursoError = if (!nombreValido) "El nombre del curso es obligatorio" else null,
            horasError = if (!horasValidas) "Ingresa un número de horas mayor que 0" else null
        )

        if (nombreValido && horasValidas) {
            val nueva = Capacitacion(
                id = (uiState.capacitaciones.maxOfOrNull { it.id } ?: 0) + 1,
                nombreCurso = uiState.nombreCurso,
                // `!!` es seguro: solo llegamos aquí si horasValidas, es decir, horasNum != null.
                horas = horasNum!!,
                estadoValidacion = "Pendiente"
            )
            uiState = uiState.copy(
                // Se agrega la nueva y se limpia el formulario para la siguiente carga.
                capacitaciones = uiState.capacitaciones + nueva,
                nombreCurso = "",
                horas = ""
            )
        }
    }
}
