package cl.cmqsalud.app.model

import org.junit.Assert.*
import org.junit.Test

/**
 * RF02 — Pruebas unitarias puras de las validaciones del formulario de
 * "Subir documento" (sin ViewModel, sin Android, sin Room).
 */
class DocumentoValidacionTest {

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `tipo vacio produce error de tipo`() {
        val (errorTipo, errorComentario) = validarCamposDocumento("", "Renovación anual")

        assertEquals("Debes seleccionar un tipo de documento", errorTipo)
        assertNull(errorComentario)
    }

    @Test
    fun `comentario mayor a 200 caracteres produce error de comentario`() {
        val (errorTipo, errorComentario) = validarCamposDocumento("Certificado", "a".repeat(201))

        assertNull(errorTipo)
        assertEquals("El comentario no puede superar los 200 caracteres", errorComentario)
    }

    @Test
    fun `caso valido no produce errores`() {
        val (errorTipo, errorComentario) = validarCamposDocumento("Certificado", "Renovación anual")

        assertNull(errorTipo)
        assertNull(errorComentario)
    }

    // ---- Comentario OPCIONAL al aprobar/rechazar ----

    @Test
    fun `comentario de revision vacio es valido porque es opcional`() {
        assertNull(validarComentarioRevision(""))
    }

    @Test
    fun `comentario de revision de exactamente 200 caracteres es valido (borde)`() {
        assertNull(validarComentarioRevision("a".repeat(200)))
    }

    @Test
    fun `comentario de revision de 201 caracteres produce error`() {
        assertEquals(
            "El comentario no puede superar los 200 caracteres",
            validarComentarioRevision("a".repeat(201))
        )
    }
}
