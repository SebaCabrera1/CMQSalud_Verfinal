package cl.cmqsalud.app.model

import org.junit.Assert.*
import org.junit.Test

/** Control de acceso: qué documentos ve cada rol. */
class PermisosTest {
    // Datos de entrada compartidos por todas las pruebas: un funcionario y dos documentos de distinto dueño (id 2 y id 7).
    private val javier = Usuario(2, "Javier Muñoz", "javier.munoz@cmq.cl", "Funcionario")
    private val docs = listOf(
        Documento(1, "Certificado", "", "2026-11-01", "Pendiente", propietarioId = 2),
        Documento(2, "Contrato", "", "2026-11-01", "Pendiente", propietarioId = 7)
    )

    // Cada prueba sigue el patrón Arrange / Act / Assert:
    //  1) Arrange: se crea el objeto y se le dan datos de entrada.
    //  2) Act: se ejecuta la acción que queremos probar.
    //  3) Assert: se compara el resultado real con el esperado (assertEquals, assertTrue...).
    // Los nombres entre acentos graves describen en español qué comportamiento se verifica.
    @Test
    fun `funcionario ve solo sus documentos`() {
        assertEquals(listOf(1), documentosVisiblesPara(docs, javier).map { it.id })
    }

    @Test
    fun `administrativo ve todos los documentos en documentos de funcionarios`() {
        val admin = Usuario(1, "Constanza", "c@cmq.cl", "Administrativo")
        assertEquals(2, documentosVisiblesPara(docs, admin, verTodos = true).size)
    }

    @Test
    fun `administrativo en mis documentos ve solo los suyos`() {
        val admin = Usuario(7, "Constanza", "c@cmq.cl", "Administrativo")
        assertEquals(listOf(2), documentosVisiblesPara(docs, admin).map { it.id })
    }

    @Test
    fun `jefatura y rrhh ven solo sus propios documentos`() {
        listOf("Jefatura", "RRHH").forEach { rol ->
            val usuario = javier.copy(rol = rol) // id 2: dueño del documento 1
            assertEquals(listOf(1), documentosVisiblesPara(docs, usuario).map { it.id })
        }
    }

    @Test
    fun `verTodos solo tiene efecto para el administrativo`() {
        listOf("Funcionario", "Jefatura", "RRHH").forEach { rol ->
            val usuario = javier.copy(rol = rol)
            assertEquals(listOf(1), documentosVisiblesPara(docs, usuario, verTodos = true).map { it.id })
        }
    }

    @Test
    fun `solo funcionario jefatura administrativo y rrhh pueden subir documentos`() {
        listOf("Funcionario", "Jefatura", "Administrativo", "RRHH").forEach { assertTrue(puedeSubirDocumentos(it)) }
        listOf("TI", "Administrador", "Otro").forEach { assertFalse(puedeSubirDocumentos(it)) }
    }

    @Test
    fun `ti y administrador no ven documentos`() {
        listOf("TI", "Administrador").forEach { rol ->
            assertTrue(documentosVisiblesPara(docs, javier.copy(rol = rol), verTodos = true).isEmpty())
        }
    }

    @Test
    fun `nadie valida sus propios documentos`() {
        val admin = Usuario(2, "Constanza", "c@cmq.cl", "Administrativo") // id 2: dueña del documento 1
        assertEquals(listOf(2), documentosPorValidar(docs, admin).map { it.id })
    }

    @Test
    fun `por validar solo incluye pendientes`() {
        val mezcla = docs + Documento(3, "Contrato", "", "2026-11-01", "Aprobado", propietarioId = 9)
        assertEquals(listOf(1, 2), documentosPorValidar(mezcla, null).map { it.id })
    }
}
