package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.cmqsalud.app.model.Documento
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.viewmodel.DocumentosViewModel

/**
 * RF03 — Validar documentos: el Administrativo aprueba o rechaza los documentos
 * pendientes. Cada decisión se guarda en Room, se registra en auditoría (RF06)
 * y notifica al funcionario dueño (RF08) a través de [onAccionRegistrada].
 *
 * @param viewModel fuente de documentos (Room) y operación de validar.
 * @param onAccionRegistrada callback hacia el NavHost con el documento actualizado y la acción.
 */
@Composable
fun ValidarDocumentosScreen(
    viewModel: DocumentosViewModel,
    // Quien valida: sus propios documentos no aparecen en la lista (no se puede auto-aprobar).
    usuario: Usuario? = null,
    // RF06 — se invoca con el documento ya actualizado para registrar la acción en auditoría.
    onAccionRegistrada: (Documento, String) -> Unit = { _, _ -> }
) {
    // Observa el StateFlow de Room respetando el ciclo de vida: deja de recolectar si la pantalla no está visible.
    val documentos by viewModel.documentos.collectAsStateWithLifecycle()
    val pendientes = viewModel.pendientes(documentos, usuario)

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Validar documentos",
            subtitulo = if (pendientes.isEmpty()) "Todo al día" else "${pendientes.size} pendiente(s) de revisión",
            icono = Icons.Default.Checklist
        )
        Spacer(Modifier.height(14.dp))

        // Documento + estado elegido (Aprobado/Rechazado) mientras se pide el comentario opcional.
        // null = no hay diálogo abierto. Es estado solo de interfaz: no cambia ningún dato todavía.
        var accionPendiente by remember { mutableStateOf<Pair<Documento, String>?>(null) }

        ListaPendientes(
            pendientes = pendientes,
            onAprobar = { doc -> accionPendiente = doc to "Aprobado" },
            onRechazar = { doc -> accionPendiente = doc to "Rechazado" }
        )

        accionPendiente?.let { (doc, estado) ->
            DialogoComentarioRevision(
                titulo = if (estado == "Aprobado") "Aprobar documento" else "Rechazar documento",
                detalle = doc.tipo,
                aprobando = estado == "Aprobado",
                onCancelar = { accionPendiente = null },
                onConfirmar = { comentario ->
                    accionPendiente = null
                    // El ViewModel guarda estado + comentario; luego avisamos a quien nos llamó (auditoría).
                    viewModel.validarDocumento(doc.id, estado, comentario) { actualizado ->
                        onAccionRegistrada(
                            actualizado,
                            if (estado == "Aprobado") "Validó documento" else "Rechazó documento"
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ListaPendientes(
    pendientes: List<Documento>,
    onAprobar: (Documento) -> Unit,
    onRechazar: (Documento) -> Unit
) {
    if (pendientes.isEmpty()) {
        EstadoVacio(Icons.Default.CheckCircle, "No hay documentos pendientes de validación.")
    } else {
        LazyColumn {
            items(pendientes) { doc ->
                TarjetaCmq(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoCircular(Icons.Default.Description)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(doc.tipo, style = MaterialTheme.typography.titleMedium)
                                if (doc.comentario.isNotBlank()) {
                                    Text(doc.comentario, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    "Cargado ${doc.fecha}" + if (doc.propietarioNombre.isNotBlank()) " · ${doc.propietarioNombre}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (doc.tieneFoto) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = "Con foto", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onAprobar(doc) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Aprobar")
                            }
                            OutlinedButton(
                                onClick = { onRechazar(doc) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Rechazar")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Vista previa con datos de ejemplo (usa la lista sin ViewModel porque este necesita un Context real).
@Preview(showBackground = true)
@Composable
fun ValidarDocumentosScreenPreview() {
    val pendientesDeEjemplo = listOf(
        Documento(1, "Certificado", "Certificado médico", "2026-11-01", "Pendiente")
    )
    ListaPendientes(pendientes = pendientesDeEjemplo, onAprobar = {}, onRechazar = {})
}
