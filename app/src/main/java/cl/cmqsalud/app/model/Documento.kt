package cl.cmqsalud.app.model

/**
 * RF02 — Modelo de datos para un documento subido por un funcionario.
 * Corresponde a la entidad DOCUMENTO del modelo relacional preliminar.
 *
 * Esta es la versión "de dominio" que usan la pantalla y el ViewModel.
 * La versión que se guarda en la base de datos es [cl.cmqsalud.app.data.local.DocumentoEntity];
 * el Repository convierte de una a otra para que la UI no dependa de Room.
 */
data class Documento(
    val id: Int,            // lo asigna Room al insertar (autoGenerate)
    val tipo: String,       // "Certificado", "Contrato" o "Capacitación"
    val comentario: String, // texto libre opcional (máx. 200 caracteres)
    val fecha: String,      // fecha de carga en formato ISO (yyyy-MM-dd)
    val estado: String,     // "Pendiente", "Aprobado" o "Rechazado" (RF03)
    // RF02 (recurso nativo: cámara) — indica si el documento tiene una foto
    // adjunta, sin cargar los bytes de la imagen en el modelo de dominio.
    val tieneFoto: Boolean = false,
    // Control de acceso: quién subió el documento.
    val propietarioId: Int = 0,
    val propietarioNombre: String = "",
    // Comentario OPCIONAL del revisor al aprobar o rechazar (vacío = sin comentario).
    val comentarioRevision: String = ""
)

/**
 * Roles que pueden SUBIR documentos propios (RF02): además del Funcionario,
 * también Jefatura, Administrativo y RRHH. TI y Administrador no suben.
 */
val rolesQueSubenDocumentos = setOf("Funcionario", "Jefatura", "Administrativo", "RRHH")

/** true si el rol puede subir documentos. Función pura: se prueba sin Android. */
fun puedeSubirDocumentos(rol: String): Boolean = rol in rolesQueSubenDocumentos

/**
 * Qué documentos ve cada rol:
 *  - "Mis documentos" ([verTodos] = false): cualquier rol que sube documentos ve SOLO los suyos.
 *  - "Documentos de funcionarios" ([verTodos] = true): solo el Administrativo ve los de todos (RF03/RF04).
 *  - Los demás roles (TI, Administrador) no ven documentos.
 *
 * Es una función pura (sin Android ni estado), por eso se puede probar
 * con una prueba unitaria simple (ver PermisosTest).
 */
fun documentosVisiblesPara(
    lista: List<Documento>,
    usuario: Usuario,
    verTodos: Boolean = false
): List<Documento> = when {
    // El personal administrativo necesita ver todo para poder validar (RF03) y buscar (RF04).
    verTodos && usuario.rol == "Administrativo" -> lista
    // Los roles que suben documentos ven solo los cuyo dueño es el usuario que inició sesión.
    puedeSubirDocumentos(usuario.rol) -> lista.filter { it.propietarioId == usuario.id }
    // Principio de mínimo privilegio: cualquier otro rol no ve documentos.
    else -> emptyList()
}

/**
 * RF03 — Documentos que [validador] puede aprobar o rechazar: los pendientes
 * que NO son suyos (nadie valida sus propios documentos).
 */
fun documentosPorValidar(lista: List<Documento>, validador: Usuario?): List<Documento> =
    lista.filter { it.estado == "Pendiente" && (validador == null || it.propietarioId != validador.id) }

/**
 * RF02 — Validaciones del formulario, separadas del ViewModel para poder
 * probarlas con pruebas unitarias puras (sin Android ni Room).
 * Devuelve (errorTipo, errorComentario); null significa "sin error".
 */
fun validarCamposDocumento(tipo: String, comentario: String): Pair<String?, String?> {
    // Validación 1: el tipo de documento es obligatorio.
    val errorTipo = if (tipo.isBlank()) "Debes seleccionar un tipo de documento" else null
    // Validación 2: el comentario es opcional, pero no puede superar 200 caracteres.
    val errorComentario =
        if (comentario.length > 200) "El comentario no puede superar los 200 caracteres" else null
    // `to` crea un Pair; quien llama lo desestructura: val (errorTipo, errorComentario) = ...
    return errorTipo to errorComentario
}

/** Largo máximo del comentario que deja el revisor al aprobar o rechazar. */
const val MAX_COMENTARIO_REVISION = 200

/**
 * Validación del comentario de revisión (opcional): vacío es válido; solo se rechaza si
 * supera [MAX_COMENTARIO_REVISION] caracteres. Devuelve el mensaje de error o null.
 */
fun validarComentarioRevision(comentario: String): String? =
    if (comentario.trim().length > MAX_COMENTARIO_REVISION)
        "El comentario no puede superar los $MAX_COMENTARIO_REVISION caracteres"
    else null
