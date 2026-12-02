package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.NotificacionDao
import cl.cmqsalud.app.data.local.NotificacionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * RF08 — Pruebas del Repository de notificaciones con un DAO falso en memoria
 * (misma interfaz que el DAO de Room, sin SQLite ni emulador).
 */
private class FakeNotificacionDao : NotificacionDao {
    private val tabla = MutableStateFlow<List<NotificacionEntity>>(emptyList())
    private var siguienteId = 1

    // Igual que la consulta real: ORDER BY id DESC (más reciente primero).
    override fun observarTodas(): Flow<List<NotificacionEntity>> =
        tabla.asStateFlow().map { lista -> lista.sortedByDescending { it.id } }

    override suspend fun insertar(notificacion: NotificacionEntity): Long {
        val conId = notificacion.copy(id = siguienteId++)
        tabla.value = tabla.value + conId
        return conId.id.toLong()
    }

    override suspend fun marcarComoLeida(id: Int) {
        tabla.value = tabla.value.map { if (it.id == id) it.copy(leida = true) else it }
    }
}

class NotificacionesRepositoryTest {

    @Test
    fun `notificar crea una notificacion no leida para el destinatario`() = runTest {
        val repository = NotificacionesRepository(FakeNotificacionDao())

        repository.notificar(2, "Tu documento Certificado fue aprobado", "2026-12-01")

        val notificacion = repository.notificaciones.first().single()
        assertEquals(2, notificacion.destinatarioId)
        assertEquals("Tu documento Certificado fue aprobado", notificacion.mensaje)
        assertEquals("2026-12-01", notificacion.fecha)
        assertFalse(notificacion.leida)
    }

    @Test
    fun `las notificaciones mas recientes aparecen primero`() = runTest {
        val repository = NotificacionesRepository(FakeNotificacionDao())

        repository.notificar(1, "Documento aprobado")
        repository.notificar(1, "Documento rechazado")

        assertEquals("Documento rechazado", repository.notificaciones.first().first().mensaje)
    }

    @Test
    fun `marcar como leida cambia solo esa notificacion`() = runTest {
        val repository = NotificacionesRepository(FakeNotificacionDao())
        repository.notificar(1, "Primera")
        repository.notificar(1, "Segunda")
        val idPrimera = repository.notificaciones.first().last().id // la primera en llegar queda al final

        repository.marcarComoLeida(idPrimera)

        val lista = repository.notificaciones.first()
        assertTrue(lista.first { it.id == idPrimera }.leida)
        assertEquals(1, lista.count { !it.leida })
    }
}
