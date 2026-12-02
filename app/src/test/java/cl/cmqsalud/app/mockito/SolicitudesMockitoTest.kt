package cl.cmqsalud.app.mockito

import cl.cmqsalud.app.data.remote.SolicitudDto
import cl.cmqsalud.app.data.remote.SolicitudesApiService
import cl.cmqsalud.app.data.repository.SolicitudesRepository
import cl.cmqsalud.app.data.repository.SolicitudesRepositoryImpl
import cl.cmqsalud.app.model.Solicitud
import cl.cmqsalud.app.viewmodel.SolicitudesUiState
import cl.cmqsalud.app.viewmodel.SolicitudesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify

/**
 * Pruebas con Mockito: en vez de escribir una clase falsa a mano, se le dice al mock
 * qué debe responder (`doReturn` / `doThrow`) y después se comprueba con `verify`
 * que la dependencia fue llamada. Nada de esto usa internet.
 *
 * Nota: se lanza RuntimeException y no IOException porque Mockito rechaza excepciones
 * "checked" en métodos que no las declaran, y las funciones Kotlin no declaran ninguna.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudesMockitoTest {

    private val solicitudes = listOf(
        Solicitud(1, "Javier Muñoz", "Permiso administrativo", "18/09/2026", "Pendiente"),
        Solicitud(2, "Paula Rojas", "Certificado médico", "19/09/2026", "Pendiente")
    )

    @Before fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun despues() = Dispatchers.resetMain()

    // ---------- ViewModel con un Repository simulado ----------

    @Test
    fun `ViewModel muestra Datos cuando el repositorio mock devuelve solicitudes`() = runTest {
        // Arrange: el mock responde con la lista
        val repo = mock<SolicitudesRepository> {
            onBlocking { obtenerSolicitudes() } doReturn solicitudes
        }
        // Act: al crearse, el ViewModel pide las solicitudes
        val vm = SolicitudesViewModel(repo)
        // Assert: estado Datos con las 2 solicitudes, y el repositorio se llamó una sola vez
        val estado = vm.uiState.value
        assertTrue(estado is SolicitudesUiState.Datos)
        assertEquals(2, (estado as SolicitudesUiState.Datos).solicitudes.size)
        verify(repo, times(1)).obtenerSolicitudes()
    }

    @Test
    fun `ViewModel muestra Error cuando el repositorio mock lanza una excepcion`() = runTest {
        val repo = mock<SolicitudesRepository> {
            onBlocking { obtenerSolicitudes() } doThrow RuntimeException("sin red")
        }
        val vm = SolicitudesViewModel(repo)
        assertTrue(vm.uiState.value is SolicitudesUiState.Error)
    }

    @Test
    fun `Reintentar vuelve a llamar al repositorio`() = runTest {
        val repo = mock<SolicitudesRepository> {
            onBlocking { obtenerSolicitudes() } doReturn solicitudes
        }
        val vm = SolicitudesViewModel(repo)
        vm.cargarSolicitudes() // equivale a pulsar "Reintentar"
        verify(repo, times(2)).obtenerSolicitudes() // una al crear + una al reintentar
    }

    // ---------- Repository con la API (Retrofit) simulada ----------

    @Test
    fun `repositorio convierte los DTO de la API mock en solicitudes normalizadas`() = runTest {
        val api = mock<SolicitudesApiService> {
            onBlocking { getSolicitudes() } doReturn listOf(
                SolicitudDto(3, "Ignacio Vera", "Curso capacitación", "20/09/2026", "pendiente")
            )
        }
        val resultado = SolicitudesRepositoryImpl(api).obtenerSolicitudes()

        assertEquals(1, resultado.size)
        assertEquals("Pendiente", resultado.first().estado) // "pendiente" fue normalizado
        verify(api).getSolicitudes()
    }

    @Test
    fun `repositorio deja pasar el error cuando la API mock falla`() = runTest {
        val api = mock<SolicitudesApiService> {
            onBlocking { getSolicitudes() } doThrow RuntimeException("404")
        }
        try {
            SolicitudesRepositoryImpl(api).obtenerSolicitudes()
            fail("Debía lanzar excepción")
        } catch (e: RuntimeException) {
            assertEquals("404", e.message) // el ViewModel la convertirá en estado Error
        }
    }
}
