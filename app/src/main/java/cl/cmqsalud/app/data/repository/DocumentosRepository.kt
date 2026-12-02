package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.local.DocumentoDao
import cl.cmqsalud.app.data.local.DocumentoEntity
import cl.cmqsalud.app.model.Documento
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Aísla al ViewModel de Room: el ViewModel solo conoce estos métodos y la
 * clase Documento (dominio). Nunca escribe SQL ni conoce DocumentoEntity.
 *
 * Recibe el DAO por constructor (inyección de dependencias manual): así en las
 * pruebas unitarias se le puede pasar un DAO falso en memoria en vez de Room real.
 */
class DocumentosRepository(private val dao: DocumentoDao) {

    // Flow de documentos de dominio: cada vez que cambia la tabla, convierte
    // cada DocumentoEntity en Documento y emite la lista nueva hacia el ViewModel.
    val documentos: Flow<List<Documento>> =
        dao.observarTodos().map { lista -> lista.map { it.aDocumento() } }

    /**
     * Inserta un documento nuevo (siempre nace como "Pendiente") y devuelve
     * el documento ya guardado, con el id que le asignó Room.
     */
    suspend fun guardar(
        tipo: String,
        comentario: String,
        fecha: String,
        foto: ByteArray?,
        propietarioId: Int,
        propietarioNombre: String
    ): Documento {
        val entidad = DocumentoEntity(
            tipo = tipo,
            comentario = comentario,
            fecha = fecha,
            estado = "Pendiente",
            foto = foto,
            propietarioId = propietarioId,
            propietarioNombre = propietarioNombre
        )
        // insertar() devuelve el id de la fila nueva; lo releemos para devolver el dato real guardado.
        val nuevoId = dao.insertar(entidad)
        return dao.obtenerPorId(nuevoId.toInt())!!.aDocumento()
    }

    /**
     * Cambia el estado de un documento (RF03) y devuelve el documento ya
     * actualizado, o null si el id no existe. Se relee de la BD para evitar
     * depender del momento en que el Flow emita la lista nueva.
     */
    suspend fun actualizarEstado(id: Int, nuevoEstado: String, comentarioRevision: String = ""): Documento? {
        // El comentario es opcional: se guarda sin espacios sobrantes ("" si no se escribió nada).
        dao.resolver(id, nuevoEstado, comentarioRevision.trim())
        return dao.obtenerPorId(id)?.aDocumento()
    }
}

// Conversión Entity (base de datos) -> Documento (dominio). Es privada: solo el
// Repository sabe cómo se traduce. La foto no viaja en el dominio, solo el
// indicador `tieneFoto`, para no cargar bytes pesados en cada lista de la UI.
private fun DocumentoEntity.aDocumento() = Documento(
    id = id,
    tipo = tipo,
    comentario = comentario,
    fecha = fecha,
    estado = estado,
    tieneFoto = foto != null,
    propietarioId = propietarioId,
    propietarioNombre = propietarioNombre,
    comentarioRevision = comentarioRevision
)
