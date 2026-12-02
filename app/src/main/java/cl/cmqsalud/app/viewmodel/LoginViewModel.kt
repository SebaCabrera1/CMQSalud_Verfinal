package cl.cmqsalud.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.cmqsalud.app.model.Usuario

/**
 * Usuarios ficticios de prueba (RNF12 — sin datos reales de funcionarios).
 * En una versión posterior esto se reemplaza por una fuente real (API/BD).
 */
// Pública porque UsuariosViewModel la usa como lista inicial del directorio (RF09).
val usuariosDePrueba = listOf(
    Usuario(1, "Constanza Díaz", "constanza.diaz@cmq.cl", "Administrativo"),
    Usuario(2, "Javier Muñoz", "javier.munoz@cmq.cl", "Funcionario"),
    Usuario(3, "Marcela Soto", "marcela.soto@cmq.cl", "Jefatura"),
    Usuario(4, "Rodrigo Pizarro", "rodrigo.pizarro@cmq.cl", "TI"),
    Usuario(5, "Fernanda Castro", "fernanda.castro@cmq.cl", "RRHH"),
    Usuario(6, "Andrea Rojas", "andrea.rojas@cmq.cl", "Administrador")
)

/**
 * Estado de la pantalla de login (RF01): lo escrito, los errores por campo (null = sin error)
 * y el usuario autenticado (null mientras nadie haya iniciado sesión).
 */
data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val correoError: String? = null,
    val passwordError: String? = null,
    val usuarioAutenticado: Usuario? = null
)

/** RF01 — ViewModel del login. Valida el formulario y autentica contra el directorio de usuarios. */
class LoginViewModel : ViewModel() {

    // Patrón de estado de MVVM: `uiState` es un estado de Compose (mutableStateOf).
    // La pantalla lo lee y se recompone sola cuando cambia; `private set` impide
    // que la UI lo modifique directamente: solo este ViewModel puede cambiarlo.
    var uiState by mutableStateOf(LoginUiState())
        private set

    // De dónde se leen los usuarios válidos. NavHost lo apunta al directorio
    // gestionado por el Administrador (RF09); por defecto, los de prueba.
    // Es una función (lambda) y no una lista fija para leer siempre la versión actual de los usuarios,
    // incluso si el Administrador cambió un rol después de crear este ViewModel.
    var directorio: () -> List<Usuario> = { usuariosDePrueba }

    fun onCorreoChange(nuevoCorreo: String) {
        uiState = uiState.copy(correo = nuevoCorreo, correoError = null)
    }

    fun onPasswordChange(nuevoPassword: String) {
        uiState = uiState.copy(password = nuevoPassword, passwordError = null)
    }

    /**
     * RF01 — Valida credenciales y autentica.
     * Validación 1: correo obligatorio y con formato válido.
     * Validación 2: contraseña obligatoria (mínimo 4 caracteres, ficticio para el MVP).
     */
    fun iniciarSesion(onExito: () -> Unit) {
        val correoValido = uiState.correo.contains("@") && uiState.correo.isNotBlank()
        val passwordValido = uiState.password.length >= 4

        // Solo entran los usuarios registrados: un correo desconocido NO debe
        // autenticar (antes entraba como Administrativo, saltándose los permisos por rol).
        // Si el correo es inválido ni siquiera se busca; `trim()` ignora espacios accidentales.
        val usuario = if (correoValido) {
            directorio().find { it.correo.equals(uiState.correo.trim(), ignoreCase = true) }
        } else null

        uiState = uiState.copy(
            // `when` sin argumento: se evalúan las condiciones en orden y gana la primera verdadera.
            correoError = when {
                !correoValido -> "Ingresa un correo válido"
                usuario == null -> "Usuario no registrado"
                else -> null
            },
            passwordError = if (!passwordValido) "La contraseña debe tener al menos 4 caracteres" else null
        )

        // Solo se autentica si el usuario existe Y la contraseña cumple. `onExito` navega al menú (lo define NavHost).
        if (usuario != null && passwordValido) {
            uiState = uiState.copy(usuarioAutenticado = usuario)
            onExito()
        }
    }

    /**
     * Cierra la sesión: borra el usuario autenticado y limpia el formulario
     * (correo y contraseña) para que el siguiente usuario parta desde cero.
     * Sin usuario autenticado, las rutas protegidas del NavHost quedan bloqueadas.
     */
    fun cerrarSesion() {
        uiState = LoginUiState()
    }
}
