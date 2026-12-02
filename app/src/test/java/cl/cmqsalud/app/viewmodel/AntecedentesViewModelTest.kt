package cl.cmqsalud.app.viewmodel

import org.junit.Assert.*
import org.junit.Test

/**
 * RF07 — Pruebas unitarias de búsqueda de antecedentes laborales.
 */
class AntecedentesViewModelTest {

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `sin busqueda muestra todos los funcionarios de prueba`() {
        val viewModel = AntecedentesViewModel()
        assertEquals(3, viewModel.uiState.funcionariosFiltrados.size)
    }

    @Test
    fun `busqueda filtra por nombre sin distinguir mayusculas`() {
        val viewModel = AntecedentesViewModel()

        viewModel.onBusquedaChange("javier")

        assertEquals(1, viewModel.uiState.funcionariosFiltrados.size)
        assertEquals("Javier Muñoz", viewModel.uiState.funcionariosFiltrados.first().nombre)
    }

    @Test
    fun `busqueda sin coincidencias retorna lista vacia`() {
        val viewModel = AntecedentesViewModel()

        viewModel.onBusquedaChange("nombre que no existe")

        assertTrue(viewModel.uiState.funcionariosFiltrados.isEmpty())
    }
}
