package cl.cmqsalud.app.viewmodel

import org.junit.Assert.*
import org.junit.Test

/** RF09 — gestión de roles. */
class UsuariosViewModelTest {

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `administrador cambia el rol de otro usuario`() {
        val vm = UsuariosViewModel()
        var registrado: String? = null

        vm.cambiarRol(actorId = 6, usuarioId = 2, nuevoRol = "RRHH") { registrado = it.rol }

        assertEquals("RRHH", vm.uiState.usuarios.first { it.id == 2 }.rol)
        assertEquals("RRHH", registrado)
        assertNull(vm.uiState.error)
    }

    @Test
    fun `nadie puede cambiar su propio rol`() {
        val vm = UsuariosViewModel()

        vm.cambiarRol(actorId = 6, usuarioId = 6, nuevoRol = "Funcionario")

        assertEquals("Administrador", vm.uiState.usuarios.first { it.id == 6 }.rol)
        assertEquals("No puedes cambiar tu propio rol", vm.uiState.error)
    }

    @Test
    fun `rol invalido se rechaza`() {
        val vm = UsuariosViewModel()

        vm.cambiarRol(actorId = 6, usuarioId = 2, nuevoRol = "SuperAdmin")

        assertEquals("Funcionario", vm.uiState.usuarios.first { it.id == 2 }.rol)
        assertEquals("Rol no válido", vm.uiState.error)
    }

    @Test
    // Prueba de integración liviana: el cambio de rol hecho en UsuariosViewModel debe verse al iniciar sesión.
    fun `login usa el directorio con roles actualizados`() {
        val usuarios = UsuariosViewModel()
        usuarios.cambiarRol(6, 2, "TI")
        val login = LoginViewModel()
        login.directorio = { usuarios.uiState.usuarios }
        login.onCorreoChange("javier.munoz@cmq.cl")
        login.onPasswordChange("1234")

        login.iniciarSesion {}

        assertEquals("TI", login.uiState.usuarioAutenticado?.rol)
    }
}
