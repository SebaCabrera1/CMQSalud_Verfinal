package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.DocumentoDao
import cl.cmqsalud.app.data.local.DocumentoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * RF02/RF03 — Pruebas unitarias del Repository usando un DAO falso en
 * memoria (implementa la misma interfaz DocumentoDao). Así se prueba la
 * lógica de guardar/actualizar sin necesitar Room ni un emulador.
 */
// "Fake" = doble de prueba: implementa la MISMA interfaz que el DAO real de Room, pero guarda todo en una
// lista en memoria. Así probamos el Repository sin SQLite, sin Android y sin emulador (rápido y determinista).
private class FakeDocumentoDao : DocumentoDao {
    // MutableStateFlow hace de "tabla": emite la lista cada vez que cambia, igual que un Flow de Room.
    private val tabla = MutableStateFlow<List<DocumentoEntity>>(emptyList())
    // Simula el autoGenerate de la clave primaria de Room.
    private var siguienteId = 1

    override fun observarTodos(): Flow<List<DocumentoEntity>> = tabla.asStateFlow()

    override suspend fun obtenerPorId(id: Int): DocumentoEntity? =
        tabla.value.find { it.id == id }

    override suspend fun insertar(documento: DocumentoEntity): Long {
        val conId = documento.copy(id = siguienteId++)
        tabla.value = tabla.value + conId
        return conId.id.toLong()
    }

    override suspend fun actualizarEstado(id: Int, nuevoEstado: String) {
        tabla.value = tabla.value.map {
            if (it.id == id) it.copy(estado = nuevoEstado) else it
        }
    }

    override suspend fun resolver(id: Int, nuevoEstado: String, comentarioRevision: String) {
        tabla.value = tabla.value.map {
            if (it.id == id) it.copy(estado = nuevoEstado, comentarioRevision = comentarioRevision) else it
        }
    }
}

// `runTest` (kotlinx-coroutines-test) permite llamar funciones `suspend` dentro de una prueba, ya que
// el Repository usa corrutinas. Se escribe `= runTest { ... }` en lugar de un bloque `{ ... }` normal.
class DocumentosRepositoryTest {

    @Test
    fun `guardar crea el documento como Pendiente`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())

        val guardado = repository.guardar(
            tipo = "Certificado",
            comentario = "Renovación anual",
            fecha = "2026-11-01",
            foto = null,
            propietarioId = 2,
            propietarioNombre = "Javier Muñoz"
        )

        assertEquals("Certificado", guardado.tipo)
        assertEquals("Pendiente", guardado.estado)
        assertFalse(guardado.tieneFoto)
        assertEquals(2, guardado.propietarioId)
        assertEquals("Javier Muñoz", guardado.propietarioNombre)
    }

    @Test
    fun `guardar con foto marca tieneFoto en true`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())

        val guardado = repository.guardar(
            tipo = "Certificado",
            comentario = "",
            fecha = "2026-11-01",
            foto = byteArrayOf(1, 2, 3),
            propietarioId = 2,
            propietarioNombre = "Javier Muñoz"
        )

        assertTrue(guardado.tieneFoto)
    }

    @Test
    fun `actualizarEstado cambia el estado del documento guardado`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())
        val guardado = repository.guardar("Certificado", "", "2026-11-01", null, 2, "Javier Muñoz")

        val actualizado = repository.actualizarEstado(guardado.id, "Aprobado")

        assertEquals("Aprobado", actualizado?.estado)
    }

    @Test
    fun `aprobar con comentario guarda el comentario de revision`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())
        val guardado = repository.guardar("Certificado", "", "2026-11-01", null, 2, "Javier Muñoz")

        val actualizado = repository.actualizarEstado(guardado.id, "Aprobado", "  Documento legible  ")

        assertEquals("Aprobado", actualizado?.estado)
        assertEquals("Documento legible", actualizado?.comentarioRevision) // sin espacios sobrantes
    }

    @Test
    fun `rechazar sin comentario deja el comentario de revision vacio`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())
        val guardado = repository.guardar("Contrato", "", "2026-11-01", null, 2, "Javier Muñoz")

        val actualizado = repository.actualizarEstado(guardado.id, "Rechazado")

        assertEquals("Rechazado", actualizado?.estado)
        assertEquals("", actualizado?.comentarioRevision)
    }

    @Test
    fun `documentos refleja los documentos guardados`() = runTest {
        val repository = DocumentosRepository(FakeDocumentoDao())
        repository.guardar("Certificado", "", "2026-11-01", null, 2, "Javier Muñoz")
        repository.guardar("Contrato", "", "2026-11-02", null, 2, "Javier Muñoz")

        // `first()` toma solo la primera emisión del Flow y termina; sin él la prueba esperaría para siempre.
        val lista = repository.documentos.first()

        assertEquals(2, lista.size)
        assertTrue(lista.any { it.tipo == "Certificado" })
        assertTrue(lista.any { it.tipo == "Contrato" })
    }
}
