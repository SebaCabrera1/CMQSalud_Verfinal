package cl.cmqsalud.app.viewmodel

import cl.cmqsalud.app.data.repository.SolicitudesRepository
import cl.cmqsalud.app.model.Solicitud
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Repositorio falso: devuelve datos fijos o falla, sin usar red. */
private class FakeSolicitudesRepository(
    private val datos: List<Solicitud> = emptyList(),
    var falla: Boolean = false
) : SolicitudesRepository {
    override suspend fun obtenerSolicitudes(): List<Solicitud> {
        if (falla) throw java.io.IOException("sin red")
        return datos
    }
}

/**
 * RF05 — Pruebas del ViewModel con los 3 estados: Cargando -> Datos | Error.
 * viewModelScope usa Dispatchers.Main, que no existe en pruebas JVM: se reemplaza con setMain.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SolicitudesViewModelTest {

    private val ejemplo = listOf(
        Solicitud(1, "Javier Muñoz", "Permiso administrativo", "18/09/2026", "Pendiente"),
        Solicitud(2, "Paula Rojas", "Certificado médico", "19/09/2026", "Pendiente"),
        Solicitud(3, "Ignacio Vera", "Curso capacitación", "20/09/2026", "Pendiente")
    )

    @Before fun antes() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun despues() = Dispatchers.resetMain()

    private fun datos(vm: SolicitudesViewModel) =
        (vm.uiState.value as SolicitudesUiState.Datos).solicitudes

    @Test
    fun `carga exitosa deja el estado en Datos con las solicitudes de la API`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        assertTrue(vm.uiState.value is SolicitudesUiState.Datos)
        assertEquals(3, datos(vm).size)
    }

    @Test
    fun `si la API falla el estado es Error y reintentar puede recuperarlo`() {
        val repo = FakeSolicitudesRepository(ejemplo, falla = true)
        val vm = SolicitudesViewModel(repo)
        assertTrue(vm.uiState.value is SolicitudesUiState.Error)

        repo.falla = false
        vm.cargarSolicitudes()
        assertTrue(vm.uiState.value is SolicitudesUiState.Datos)
    }

    @Test
    fun `aprobar solicitud cambia su estado a Aprobada y entrega la solicitud actualizada`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        var actualizada: Solicitud? = null
        vm.aprobarSolicitud(1) { actualizada = it }

        assertEquals("Aprobada", actualizada?.estado)
        assertEquals("Aprobada", datos(vm).first { it.id == 1 }.estado)
    }

    @Test
    fun `rechazar solicitud cambia su estado a Rechazada`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        vm.rechazarSolicitud(1) {}
        assertEquals("Rechazada", datos(vm).first { it.id == 1 }.estado)
    }

    @Test
    fun `aprobar una solicitud no afecta a las demas`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        vm.aprobarSolicitud(1) {}
        assertEquals("Pendiente", datos(vm).first { it.id == 2 }.estado)
    }

    @Test
    fun `una solicitud ya resuelta no se puede cambiar de nuevo`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        vm.aprobarSolicitud(1) {}
        var avisos = 0
        vm.rechazarSolicitud(1) { avisos++ }

        assertEquals("Aprobada", datos(vm).first { it.id == 1 }.estado)
        assertEquals(0, avisos) // tampoco se registra en auditoría
    }

    // ---- Comentario OPCIONAL al aprobar/rechazar ----

    @Test
    fun `aprobar con comentario guarda el comentario sin espacios sobrantes`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        vm.aprobarSolicitud(1, "  Cumple los requisitos  ") {}
        assertEquals("Cumple los requisitos", datos(vm).first { it.id == 1 }.comentarioRevision)
    }

    @Test
    fun `rechazar sin comentario deja el comentario vacio`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        vm.rechazarSolicitud(2) {}
        assertEquals("Rechazada", datos(vm).first { it.id == 2 }.estado)
        assertEquals("", datos(vm).first { it.id == 2 }.comentarioRevision)
    }

    @Test
    fun `un comentario de mas de 200 caracteres no cambia la solicitud`() {
        val vm = SolicitudesViewModel(FakeSolicitudesRepository(ejemplo))
        var avisos = 0
        vm.aprobarSolicitud(1, "a".repeat(201)) { avisos++ }
        assertEquals("Pendiente", datos(vm).first { it.id == 1 }.estado)
        assertEquals(0, avisos)
    }
}
