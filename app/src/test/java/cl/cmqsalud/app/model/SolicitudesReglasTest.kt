package cl.cmqsalud.app.model

import cl.cmqsalud.app.data.remote.SolicitudDto
import cl.cmqsalud.app.data.remote.toModelo
import org.junit.Assert.*
import org.junit.Test

/**
 * Pruebas de funciones puras (sin Android ni red):
 *  - normalizarEstado   (regla de negocio)
 *  - SolicitudDto.toModelo (mapper JSON -> modelo)
 *  - contarPendientes
 */
class SolicitudesReglasTest {

    // CASO VÁLIDO
    @Test
    fun `normalizarEstado respeta un estado valido`() {
        assertEquals("Aprobada", normalizarEstado("Aprobada"))
    }

    // CASO QUE EXPUSO UN ERROR: la primera versión devolvía el texto tal cual y
    // "pendiente" (minúscula, como llega en el JSON de ejemplo) no era igual a "Pendiente",
    // por lo que la tarjeta no mostraba los botones Aprobar/Rechazar. Se corrigió con lowercase().
    @Test
    fun `normalizarEstado corrige mayusculas y espacios que vienen de la API`() {
        assertEquals("Pendiente", normalizarEstado("pendiente"))
        assertEquals("Rechazada", normalizarEstado("  RECHAZADA "))
    }

    // CASO BORDE / INVÁLIDO
    @Test
    fun `normalizarEstado con null o texto desconocido queda Pendiente`() {
        assertEquals("Pendiente", normalizarEstado(null))
        assertEquals("Pendiente", normalizarEstado("lo que sea"))
    }

    @Test
    fun `el mapper convierte un DTO completo en una Solicitud`() {
        val s = SolicitudDto(4, "Carla Soto", "Permiso administrativo", "21/09/2026", "aprobada").toModelo()
        assertEquals(Solicitud(4, "Carla Soto", "Permiso administrativo", "21/09/2026", "Aprobada"), s)
    }

    @Test
    fun `el mapper no se cae si la API omite campos`() {
        val s = SolicitudDto(null, null, null, null, null).toModelo()
        assertEquals("Sin nombre", s.nombreFuncionario)
        assertEquals("Pendiente", s.estado)
    }

    @Test
    fun `contarPendientes ignora las ya resueltas y la lista vacia da cero`() {
        val lista = listOf(
            Solicitud(1, "A", "x", "d", "Pendiente"),
            Solicitud(2, "B", "x", "d", "Aprobada"),
            Solicitud(3, "C", "x", "d", "Pendiente")
        )
        assertEquals(2, lista.contarPendientes())
        assertEquals(0, emptyList<Solicitud>().contarPendientes())
    }
}
