package cl.cmqsalud.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.cmqsalud.app.model.Usuario

/** Lista cerrada de roles válidos; `cambiarRol` rechaza cualquier otro valor. */
val rolesDisponibles = listOf("Funcionario", "Administrativo", "Jefatura", "RRHH", "TI", "Administrador")

/** Estado de la gestión de usuarios: directorio actual y último mensaje de error (null = sin error). */
data class UsuariosUiState(
    val usuarios: List<Usuario> = usuariosDePrueba,
    val error: String? = null
)

/**
 * RF09 — El Administrador gestiona usuarios y roles.
 * Reglas: el rol debe ser válido y nadie puede cambiar su propio rol
 * (así siempre queda al menos un Administrador).
 */
class UsuariosViewModel : ViewModel() {

    // Patrón de estado de MVVM: `uiState` es un estado de Compose (mutableStateOf).
    // La pantalla lo lee y se recompone sola cuando cambia; `private set` impide
    // que la UI lo modifique directamente: solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(UsuariosUiState())
        private set

    /**
     * Cambia el rol de `usuarioId`. `actorId` es quien lo hace (el Administrador logueado).
     * `onRegistrado` recibe el usuario ya actualizado para que NavHost lo anote en auditoría.
     */
    fun cambiarRol(
        actorId: Int,
        usuarioId: Int,
        nuevoRol: String,
        onRegistrado: (Usuario) -> Unit = {}
    ) {
        if (usuarioId == actorId) {
            uiState = uiState.copy(error = "No puedes cambiar tu propio rol")
            return
        }
        if (nuevoRol !in rolesDisponibles) {
            uiState = uiState.copy(error = "Rol no válido")
            return
        }
        // Se guarda el usuario modificado dentro del map para poder entregarlo al callback después.
        var actualizado: Usuario? = null
        uiState = uiState.copy(
            error = null,
            usuarios = uiState.usuarios.map {
                if (it.id == usuarioId) it.copy(rol = nuevoRol).also { u -> actualizado = u } else it
            }
        )
        // Si ningún usuario coincidía con el id, `actualizado` sigue null y no se llama al callback.
        actualizado?.let(onRegistrado)
    }
}
