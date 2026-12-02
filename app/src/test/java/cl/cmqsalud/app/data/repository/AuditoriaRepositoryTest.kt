package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.RegistroAuditoriaDao
import cl.cmqsalud.app.data.local.RegistroAuditoriaEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * RF06 — Pruebas del Repository de auditoría con un DAO falso en memoria
 * (misma interfaz que el DAO de Room, sin SQLite ni emulador).
 */
private class FakeRegistroAuditoriaDao : RegistroAuditoriaDao {
    private val tabla = MutableStateFlow<List<RegistroAuditoriaEntity>>(emptyList())
    private var siguienteId = 1

    // Igual que la consulta real: ORDER BY id DESC (más reciente primero).
    override fun observarTodos(): Flow<List<RegistroAuditoriaEntity>> =
        tabla.asStateFlow().map { lista -> lista.sortedByDescending { it.id } }

    override suspend fun insertar(registro: RegistroAuditoriaEntity): Long {
        val conId = registro.copy(id = siguienteId++)
        tabla.value = tabla.value + conId
        return conId.id.toLong()
    }
}

class AuditoriaRepositoryTest {

    @Test
    fun `registrar guarda quien que y sobre que`() = runTest {
        val repository = AuditoriaRepository(FakeRegistroAuditoriaDao())

        repository.registrar("Constanza Díaz", "Subió documento", "Certificado", "23/11/2026 10:00")

        val registro = repository.registros.first().single()
        assertEquals("Constanza Díaz", registro.usuario)
        assertEquals("Subió documento", registro.accion)
        assertEquals("Certificado", registro.entidadAfectada)
        assertEquals("23/11/2026 10:00", registro.fechaHora)
    }

    @Test
    fun `los registros mas recientes aparecen primero`() = runTest {
        val repository = AuditoriaRepository(FakeRegistroAuditoriaDao())

        repository.registrar("Javier Muñoz", "Inició sesión", "Sistema")
        repository.registrar("Constanza Díaz", "Aprobó documento", "Certificado")

        val acciones = repository.registros.first().map { it.accion }
        assertEquals(listOf("Aprobó documento", "Inició sesión"), acciones)
    }

    @Test
    fun `los ids son correlativos`() = runTest {
        val repository = AuditoriaRepository(FakeRegistroAuditoriaDao())

        repository.registrar("A", "acción 1", "x")
        repository.registrar("B", "acción 2", "y")

        assertEquals(listOf(2, 1), repository.registros.first().map { it.id })
    }

    @Test
    fun `si no se entrega fecha se usa la actual con formato dd-MM-yyyy HH-mm`() = runTest {
        val repository = AuditoriaRepository(FakeRegistroAuditoriaDao())

        repository.registrar("A", "acción", "x")

        val fecha = repository.registros.first().single().fechaHora
        assertTrue(Regex("""\d{2}/\d{2}/\d{4} \d{2}:\d{2}""").matches(fecha))
    }
}
