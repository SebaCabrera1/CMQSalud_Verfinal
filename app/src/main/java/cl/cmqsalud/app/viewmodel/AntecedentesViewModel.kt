package cl.cmqsalud.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.cmqsalud.app.model.Funcionario

/**
 * Funcionarios ficticios de prueba (RNF12 — sin datos reales).
 * En una versión posterior esto vendrá de la misma fuente que alimenta USUARIO.
 */
private val funcionariosDePrueba = listOf(
    Funcionario(1, "Javier Muñoz", "Técnico paramédico", "CESFAM Placeres", "Contrata", "03/2022"),
    Funcionario(2, "Paula Rojas", "Enfermera", "CESFAM O'Higgins", "Planta", "07/2019"),
    Funcionario(3, "Ignacio Vera", "Administrativo", "CECOSF Manuel Bustos", "Honorarios", "01/2024")
)

/**
 * Estado de la pantalla de antecedentes (RF07): la lista completa y el texto de búsqueda.
 * Es inmutable: para "cambiarlo" se crea una copia con `copy(...)`, lo que permite a Compose detectar el cambio.
 */
data class AntecedentesUiState(
    val funcionarios: List<Funcionario> = funcionariosDePrueba,
    val busqueda: String = ""
) {
    // RF07 — búsqueda por nombre, mismo patrón que RF04 en Mis documentos.
    val funcionariosFiltrados: List<Funcionario>
        get() = if (busqueda.isBlank()) funcionarios
        else funcionarios.filter { it.nombre.contains(busqueda, ignoreCase = true) }
}

/** RF07 — ViewModel de la consulta de antecedentes laborales (RR.HH.). Solo maneja la búsqueda por nombre. */
class AntecedentesViewModel : ViewModel() {

    // Patrón de estado de MVVM: `uiState` es un estado de Compose (mutableStateOf).
    // La pantalla lo lee y se recompone sola cuando cambia; `private set` impide
    // que la UI lo modifique directamente: solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(AntecedentesUiState())
        private set

    // Evento de la UI: cada letra tecleada llega aquí y se guarda en el estado.
    // El filtrado NO se guarda: se calcula en `funcionariosFiltrados`, así nunca queda desincronizado.
    fun onBusquedaChange(nuevaBusqueda: String) {
        uiState = uiState.copy(busqueda = nuevaBusqueda)
    }
}
