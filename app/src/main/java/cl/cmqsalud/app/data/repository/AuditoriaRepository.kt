package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.RegistroAuditoriaDao
import cl.cmqsalud.app.data.local.RegistroAuditoriaEntity
import cl.cmqsalud.app.model.RegistroAuditoria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * RF06 — Aísla al ViewModel de Room para la auditoría. Recibe el DAO por
 * constructor, así en las pruebas se usa un DAO falso en memoria.
 */
class AuditoriaRepository(private val dao: RegistroAuditoriaDao) {

    // Registros de dominio, del más reciente al más antiguo (el orden lo da la consulta del DAO).
    val registros: Flow<List<RegistroAuditoria>> =
        dao.observarTodos().map { lista -> lista.map { it.aRegistro() } }

    /**
     * Guarda un registro (quién, qué, sobre qué). La fecha y hora se pueden entregar
     * (útil en pruebas); por defecto es el momento actual.
     */
    suspend fun registrar(
        usuario: String,
        accion: String,
        entidadAfectada: String,
        fechaHora: String = ahora()
    ) {
        dao.insertar(
            RegistroAuditoriaEntity(
                usuario = usuario,
                accion = accion,
                entidadAfectada = entidadAfectada,
                fechaHora = fechaHora
            )
        )
    }

    private companion object {
        // Formato visible de la fecha/hora; se crea una sola vez.
        val formato: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        fun ahora(): String = LocalDateTime.now().format(formato)
    }
}

// Conversión Entity (base de datos) -> RegistroAuditoria (dominio); solo el Repository la conoce.
private fun RegistroAuditoriaEntity.aRegistro() = RegistroAuditoria(
    id = id,
    usuario = usuario,
    accion = accion,
    entidadAfectada = entidadAfectada,
    fechaHora = fechaHora
)
