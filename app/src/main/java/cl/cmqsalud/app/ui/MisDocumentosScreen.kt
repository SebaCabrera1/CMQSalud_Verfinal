package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.cmqsalud.app.model.Documento
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.model.documentosVisiblesPara
import cl.cmqsalud.app.viewmodel.DocumentosViewModel

private val filtrosEstado = listOf("Todos", "Pendiente", "Aprobado", "Rechazado")

/**
 * RF02/RF04 — Lista de documentos con búsqueda por tipo y filtro por estado.
 * Por defecto cada usuario ve solo sus documentos; con [verTodos] el Administrativo ve los de todos.
 *
 * @param viewModel entrega los documentos (desde Room) y guarda búsqueda/filtro.
 * @param usuario usuario autenticado; define qué documentos puede ver (control de acceso).
 * @param verTodos modo "Documentos de funcionarios" (solo tiene efecto para el Administrativo).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MisDocumentosScreen(
    viewModel: DocumentosViewModel,
    usuario: Usuario,
    // true solo en "Documentos de funcionarios" (Administrativo): lista los de todos en vez de los propios.
    verTodos: Boolean = false
) {
    val uiState = viewModel.uiState
    // RF02/RF04 — la lista ya no vive en uiState: llega desde Room como
    // StateFlow y se observa respetando el ciclo de vida de la pantalla.
    val todos by viewModel.documentos.collectAsStateWithLifecycle()
    // Control de acceso: cada rol ve solo los documentos que le corresponden.
    val documentos = documentosVisiblesPara(todos, usuario, verTodos)
    // Orden de las capas: Room -> permisos por rol (arriba) -> búsqueda/filtro del usuario (aquí).
    val documentosFiltrados = viewModel.filtrar(documentos)

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = if (verTodos) "Documentos de funcionarios" else "Mis documentos",
            subtitulo = "${documentosFiltrados.size} de ${documentos.size} documentos",
            icono = Icons.Default.Description
        )
        Spacer(Modifier.height(14.dp))

        // RF04 — búsqueda por tipo de documento
        OutlinedTextField(
            value = uiState.busqueda,
            onValueChange = viewModel::onBusquedaChange,
            label = { Text("Buscar documento") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        // RF04 — filtro por estado
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            filtrosEstado.forEach { filtro ->
                FilterChip(
                    // El chip activo es el que coincide con el filtro guardado en el ViewModel.
                    selected = uiState.filtroEstado == filtro,
                    onClick = { viewModel.onFiltroEstadoChange(filtro) },
                    label = { Text(filtro) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        ListaDocumentos(
            documentos = documentosFiltrados,
            mensajeVacio = if (documentos.isEmpty()) (if (verTodos) "Aún no hay documentos cargados." else "Aún no has cargado documentos.")
                else "No hay documentos que coincidan con tu búsqueda."
        )
    }
}

// Composable sin ViewModel: solo dibuja una lista de documentos. Se
// reutiliza en la pantalla real y en el @Preview (que no puede instanciar
// un AndroidViewModel, porque necesita un Context real de la app).
@Composable
private fun ListaDocumentos(documentos: List<Documento>, mensajeVacio: String) {
    if (documentos.isEmpty()) {
        EstadoVacio(Icons.Default.FolderOpen, mensajeVacio)
    } else {
        LazyColumn {
            // LazyColumn dibuja solo las tarjetas visibles en pantalla.
            items(documentos) { doc ->
                TarjetaCmq(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        IconoCircular(Icons.Default.Description)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(doc.tipo, style = MaterialTheme.typography.titleMedium)
                            if (doc.comentario.isNotBlank()) {
                                Text(doc.comentario, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (doc.propietarioNombre.isNotBlank()) {
                                Text("Funcionario: ${doc.propietarioNombre}", style = MaterialTheme.typography.bodySmall)
                            }
                            // Comentario que dejó el revisor al aprobar o rechazar (solo si lo hay).
                            ComentarioRevision(doc.comentarioRevision, Modifier.padding(top = 6.dp))
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EstadoChip(doc.estado)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Cargado ${doc.fecha}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (doc.tieneFoto) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Default.PhotoCamera,
                                        contentDescription = "Con foto",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MisDocumentosScreenPreview() {
    val documentosDeEjemplo = listOf(
        Documento(1, "Certificado", "Certificado médico", "2026-11-01", "Pendiente"),
        Documento(2, "Contrato", "", "2026-10-28", "Aprobado", tieneFoto = true)
    )
    ListaDocumentos(documentos = documentosDeEjemplo, mensajeVacio = "")
}
