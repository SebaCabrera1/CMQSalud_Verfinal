package cl.cmqsalud.app.viewmodel

import org.junit.Assert.*
import org.junit.Test

/**
 * RF10 — Pruebas unitarias de registro de capacitaciones.
 */
class CapacitacionesViewModelTest {

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `nombre de curso vacio muestra error y no registra`() {
        val viewModel = CapacitacionesViewModel()
        viewModel.onHorasChange("8")

        viewModel.registrarCapacitacion()

        assertEquals("El nombre del curso es obligatorio", viewModel.uiState.nombreCursoError)
        assertTrue(viewModel.uiState.capacitaciones.isEmpty())
    }

    @Test
    fun `horas no numericas muestran error y no registra`() {
        val viewModel = CapacitacionesViewModel()
        viewModel.onNombreCursoChange("RCP básico")
        viewModel.onHorasChange("ocho")

        viewModel.registrarCapacitacion()

        assertEquals("Ingresa un número de horas mayor que 0", viewModel.uiState.horasError)
        assertTrue(viewModel.uiState.capacitaciones.isEmpty())
    }

    @Test
    fun `horas en 0 o negativas muestran error`() {
        val viewModel = CapacitacionesViewModel()
        viewModel.onNombreCursoChange("RCP básico")
        viewModel.onHorasChange("0")

        viewModel.registrarCapacitacion()

        assertNotNull(viewModel.uiState.horasError)
        assertTrue(viewModel.uiState.capacitaciones.isEmpty())
    }

    @Test
    fun `caso valido registra la capacitacion como Pendiente y limpia el formulario`() {
        val viewModel = CapacitacionesViewModel()
        viewModel.onNombreCursoChange("RCP básico")
        viewModel.onHorasChange("8")

        viewModel.registrarCapacitacion()

        assertEquals(1, viewModel.uiState.capacitaciones.size)
        val registrada = viewModel.uiState.capacitaciones.first()
        assertEquals("RCP básico", registrada.nombreCurso)
        assertEquals(8, registrada.horas)
        assertEquals("Pendiente", registrada.estadoValidacion)
        assertEquals("", viewModel.uiState.nombreCurso)
        assertEquals("", viewModel.uiState.horas)
    }
}
