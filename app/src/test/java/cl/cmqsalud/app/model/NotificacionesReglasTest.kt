package cl.cmqsalud.app.model

import org.junit.Assert.*
import org.junit.Test

/**
 * RF08 — Reglas puras de notificaciones: quién ve qué, contador y a quién avisar.
 */
class NotificacionesReglasTest {

    private val lista = listOf(
        Notificacion(1, "Para el usuario 1", "2026-12-01", destinatarioId = 1),
        Notificacion(2, "Para el usuario 2", "2026-12-01", destinatarioId = 2),
        Notificacion(3, "Leída del usuario 2", "2026-12-01", leida = true, destinatarioId = 2)
    )

    @Test
    fun `cada usuario ve solo sus notificaciones`() {
        assertEquals(listOf(1), notificacionesDe(lista, 1).map { it.id })
        assertEquals(listOf(2, 3), notificacionesDe(lista, 2).map { it.id })
        assertTrue(notificacionesDe(lista, 3).isEmpty())
    }

    @Test
    fun `el contador cuenta solo las no leidas del usuario`() {
        assertEquals(1, contarNoLeidas(lista, 1))
        assertEquals(1, contarNoLeidas(lista, 2)) // la 3 ya está leída
        assertEquals(0, contarNoLeidas(lista, 3))
    }

    private val usuarios = listOf(
        Usuario(1, "Constanza", "c@cmq.cl", "Administrativo"),
        Usuario(2, "Javier", "j@cmq.cl", "Funcionario"),
        Usuario(3, "Pedro", "p@cmq.cl", "Administrativo")
    )

    @Test
    fun `un documento nuevo avisa a los administrativos`() {
        val destinatarios = destinatariosDeDocumentoNuevo(usuarios, usuarios[1])
        assertEquals(listOf(1, 3), destinatarios.map { it.id })
    }

    @Test
    fun `un administrativo que sube un documento no se avisa a si mismo`() {
        val destinatarios = destinatariosDeDocumentoNuevo(usuarios, usuarios[0])
        assertEquals(listOf(3), destinatarios.map { it.id })
    }

    // ---- Mensaje de revisión con comentario opcional ----

    @Test
    fun `mensaje de revision sin comentario no agrega texto extra`() {
        val doc = Documento(1, "Certificado", "", "2026-11-01", "Aprobado")
        assertEquals("Tu documento \"Certificado\" fue aprobado", mensajeDeRevision(doc))
    }

    @Test
    fun `mensaje de revision incluye el comentario del revisor`() {
        val doc = Documento(1, "Contrato", "", "2026-11-01", "Rechazado", comentarioRevision = "Falta la firma")
        assertEquals(
            "Tu documento \"Contrato\" fue rechazado. Comentario: Falta la firma",
            mensajeDeRevision(doc)
        )
    }
}
