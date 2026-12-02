package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.cmqsalud.app.model.puedeResolverse
import cl.cmqsalud.app.viewmodel.SolicitudesUiState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.cmqsalud.app.model.Solicitud
import cl.cmqsalud.app.viewmodel.SolicitudesViewModel

/**
 * RF05 — Bandeja de solicitudes: la Jefatura revisa y aprueba o rechaza.
 * Rol que la usa: Jefatura.
 *
 * @param viewModel dueño de la lista de solicitudes y de la lógica de aprobar/rechazar.
 * @param onAccionRegistrada callback hacia afuera (NavHost) para dejar rastro en la
 *        auditoría (RF06) sin que esta pantalla conozca a AuditoriaViewModel.
 */
@Composable
fun BandejaSolicitudesScreen(
    viewModel: SolicitudesViewModel = viewModel(),
    // RF06 — se invoca con la solicitud ya actualizada cada vez que se aprueba o rechaza,
    // para que quien use esta pantalla pueda registrar la acción en el historial de auditoría.
    onAccionRegistrada: (Solicitud, String) -> Unit = { _, _ -> }
) {
    // StateFlow -> State de Compose: la pantalla se redibuja cada vez que cambia el estado.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Solicitudes",
            subtitulo = "Permisos y trámites del equipo",
            icono = Icons.Default.Checklist
        )
        Spacer(Modifier.height(14.dp))

        // Un caso por cada estado: Cargando -> Datos | Error.
        when (val estado = uiState) {
            is SolicitudesUiState.Cargando -> Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Cargando solicitudes...")
                }
            }

            is SolicitudesUiState.Error -> Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconoCircular(
                    Icons.Default.CloudOff,
                    fondo = MaterialTheme.colorScheme.errorContainer,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    tamano = 72
                )
                Spacer(Modifier.height(12.dp))
                Text(estado.mensaje, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.cargarSolicitudes() }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reintentar")
                }
            }

            is SolicitudesUiState.Datos -> ListaSolicitudes(estado.solicitudes, viewModel, onAccionRegistrada)
        }
    }
}

@Composable
private fun ListaSolicitudes(
    solicitudes: List<Solicitud>,
    viewModel: SolicitudesViewModel,
    onAccionRegistrada: (Solicitud, String) -> Unit
) {
    // Solicitud + si se está aprobando (true) o rechazando (false), mientras se pide el comentario opcional.
    var accionPendiente by remember { mutableStateOf<Pair<Solicitud, Boolean>?>(null) }

    accionPendiente?.let { (solicitud, aprobando) ->
        DialogoComentarioRevision(
            titulo = if (aprobando) "Aprobar solicitud" else "Rechazar solicitud",
            detalle = "${solicitud.tipo} · ${solicitud.nombreFuncionario}",
            aprobando = aprobando,
            onCancelar = { accionPendiente = null },
            onConfirmar = { comentario ->
                accionPendiente = null
                if (aprobando) {
                    viewModel.aprobarSolicitud(solicitud.id, comentario) { actualizada ->
                        onAccionRegistrada(actualizada, "Aprobó solicitud")
                    }
                } else {
                    viewModel.rechazarSolicitud(solicitud.id, comentario) { actualizada ->
                        onAccionRegistrada(actualizada, "Rechazó solicitud")
                    }
                }
            }
        )
    }

    LazyColumn {
        items(solicitudes) { solicitud ->
            TarjetaCmq(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(Icons.Default.Person)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(solicitud.nombreFuncionario, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${solicitud.tipo} · ${solicitud.fecha}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!solicitud.puedeResolverse()) EstadoChip(solicitud.estado)
                    }
                    ComentarioRevision(solicitud.comentarioRevision, Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(12.dp))

                    if (solicitud.puedeResolverse()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { accionPendiente = solicitud to true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Aprobar")
                            }
                            OutlinedButton(
                                onClick = { accionPendiente = solicitud to false },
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

// Vista previa para Android Studio.
@Preview(showBackground = true)
@Composable
fun BandejaSolicitudesScreenPreview() {
    BandejaSolicitudesScreen()
}
