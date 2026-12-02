package cl.cmqsalud.app.viewmodel

import org.junit.Assert.*
import org.junit.Test

/**
 * RF01 — Pruebas unitarias del login.
 * Caso válido: correo + contraseña correctos autentican al usuario.
 * Caso inválido: correo mal formado o contraseña muy corta, con mensaje visible.
 */
class LoginViewModelTest {

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `correo vacio muestra error y no autentica`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("")
        viewModel.onPasswordChange("1234")

        var seEjecutoExito = false
        viewModel.iniciarSesion { seEjecutoExito = true }

        assertEquals("Ingresa un correo válido", viewModel.uiState.correoError)
        assertFalse(seEjecutoExito)
        assertNull(viewModel.uiState.usuarioAutenticado)
    }

    @Test
    fun `correo sin arroba muestra error`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("javier.munoz-cmq.cl")
        viewModel.onPasswordChange("1234")

        viewModel.iniciarSesion {}

        assertNotNull(viewModel.uiState.correoError)
    }

    @Test
    fun `contrasena menor a 4 caracteres muestra error`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("javier.munoz@cmq.cl")
        viewModel.onPasswordChange("123")

        viewModel.iniciarSesion {}

        assertEquals(
            "La contraseña debe tener al menos 4 caracteres",
            viewModel.uiState.passwordError
        )
    }

    @Test
    fun `credenciales validas autentican al usuario correcto y ejecutan onExito`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("javier.munoz@cmq.cl")
        viewModel.onPasswordChange("1234")

        var seEjecutoExito = false
        viewModel.iniciarSesion { seEjecutoExito = true }

        assertTrue(seEjecutoExito)
        assertNull(viewModel.uiState.correoError)
        assertNull(viewModel.uiState.passwordError)
        assertEquals("Javier Muñoz", viewModel.uiState.usuarioAutenticado?.nombre)
        assertEquals("Funcionario", viewModel.uiState.usuarioAutenticado?.rol)
    }

    @Test
    // Regla de seguridad: un correo con formato válido pero desconocido NO debe entrar al sistema.
    fun `correo valido no registrado no autentica`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("alguien@cmq.cl")
        viewModel.onPasswordChange("1234")

        var seEjecutoExito = false
        viewModel.iniciarSesion { seEjecutoExito = true }

        assertEquals("Usuario no registrado", viewModel.uiState.correoError)
        assertFalse(seEjecutoExito)
        assertNull(viewModel.uiState.usuarioAutenticado)
    }

    @Test
    // RF01 — cerrar sesión borra al usuario autenticado y limpia el formulario.
    fun `cerrar sesion borra el usuario y limpia el formulario`() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoChange("javier.munoz@cmq.cl")
        viewModel.onPasswordChange("1234")
        viewModel.iniciarSesion {}
        assertNotNull(viewModel.uiState.usuarioAutenticado)

        viewModel.cerrarSesion()

        assertNull(viewModel.uiState.usuarioAutenticado)
        assertEquals("", viewModel.uiState.correo)
        assertEquals("", viewModel.uiState.password)
    }
}
