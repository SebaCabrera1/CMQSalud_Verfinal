package cl.cmqsalud.app.ui


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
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
import cl.cmqsalud.app.model.RegistroAuditoria
import cl.cmqsalud.app.viewmodel.AuditoriaViewModel

/**
 * RF06/RF11 — Historial de auditoría: muestra quién hizo qué y cuándo.
 * Rol que la usa: TI. Es de solo lectura; los registros los crean otras
 * pantallas mediante AuditoriaViewModel.registrar() (ver CmqSaludNavHost).
 *
 * @param viewModel ViewModel compartido a nivel de NavHost con la lista de registros.
 */
@Composable
fun AuditoriaScreen(viewModel: AuditoriaViewModel) {
    // Historial desde Room como StateFlow: si llega un registro nuevo, la lista se redibuja sola.
    val registros by viewModel.registros.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Historial de auditoría",
            subtitulo = "Registro de acciones en el sistema",
            icono = Icons.Default.History
        )
        Spacer(Modifier.height(14.dp))
        ListaRegistros(registros)
    }
}

// Composable sin ViewModel: solo dibuja los registros. Se reutiliza en la pantalla real y en el @Preview
// (que no puede crear un AndroidViewModel porque necesita un Context real).
@Composable
private fun ListaRegistros(registros: List<RegistroAuditoria>) {
    // Estado vacío: se informa al usuario en vez de mostrar una pantalla en blanco.
    if (registros.isEmpty()) {
        EstadoVacio(Icons.Default.History, "Aún no se han registrado acciones.")
    } else {
        LazyColumn {
            // Una tarjeta por registro; el DAO ya los entrega del más reciente al más antiguo.
            items(registros) { registro ->
                TarjetaCmq(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(
                            iconoDeAccion(registro.accion),
                            fondo = MaterialTheme.colorScheme.secondaryContainer,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(registro.accion, style = MaterialTheme.typography.titleMedium)
                            Text(registro.entidadAfectada, style = MaterialTheme.typography.bodySmall)
                            Text(
                                // Quién (usuario) y cuándo (fechaHora) — los metadatos exigidos por RF06.
                                "${registro.usuario} · ${registro.fechaHora}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// Vista previa con datos de ejemplo para Android Studio.
// Ícono según el tipo de acción (solo presentación; no cambia el registro guardado).
private fun iconoDeAccion(accion: String): ImageVector = when {
    accion.contains("sesión") -> Icons.Default.Lock
    accion.contains("Subió") -> Icons.Default.Upload
    accion.contains("Rechaz") -> Icons.Default.Cancel
    accion.contains("Valid") || accion.contains("Aprob") -> Icons.Default.CheckCircle
    accion.contains("rol") -> Icons.Default.People
    else -> Icons.Default.History
}

@Preview(showBackground = true)
@Composable
fun AuditoriaScreenPreview() {
    ListaRegistros(
        listOf(
            RegistroAuditoria(2, "Marcela Soto", "Aprobó solicitud", "Permiso administrativo", "23/11/2026 10:05"),
            RegistroAuditoria(1, "Constanza Díaz", "Subió documento", "Certificado", "23/11/2026 10:00")
        )
    )
}
