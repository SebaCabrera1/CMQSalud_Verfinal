package cl.cmqsalud.app.ui


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.cmqsalud.app.model.Notificacion
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.model.notificacionesDe
import cl.cmqsalud.app.viewmodel.NotificacionesViewModel

/**
 * RF08 — Bandeja de notificaciones del Funcionario.
 * Cada usuario ve solo las notificaciones dirigidas a él (destinatarioId).
 * Tocar una notificación la marca como leída; las no leídas muestran un punto.
 *
 * @param viewModel lista de notificaciones compartida a nivel de NavHost.
 * @param usuario usuario autenticado; se usa para filtrar sus notificaciones.
 */
@Composable
fun NotificacionesScreen(viewModel: NotificacionesViewModel, usuario: Usuario) {
    // Todas las notificaciones desde Room (StateFlow); la pantalla se redibuja sola cuando cambian.
    val todas by viewModel.notificaciones.collectAsStateWithLifecycle()
    // Filtro de privacidad: notificacionesDe() deja solo las de este usuario.
    val misNotificaciones = notificacionesDe(todas, usuario.id)

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        val sinLeer = misNotificaciones.count { !it.leida }
        EncabezadoSeccion(
            titulo = "Notificaciones",
            subtitulo = if (sinLeer == 0) "Estás al día" else "$sinLeer sin leer · toca una para marcarla como leída",
            icono = Icons.Default.Notifications
        )
        Spacer(Modifier.height(14.dp))
        ListaNotificaciones(misNotificaciones, onLeida = viewModel::marcarComoLeida)
    }
}

// Composable sin ViewModel: solo dibuja la lista. Se reutiliza en la pantalla real y en el @Preview
// (que no puede crear un AndroidViewModel porque necesita un Context real).
@Composable
private fun ListaNotificaciones(notificaciones: List<Notificacion>, onLeida: (Int) -> Unit) {
    if (notificaciones.isEmpty()) {
        EstadoVacio(Icons.Default.NotificationsNone, "No tienes notificaciones por ahora.")
    } else {
        LazyColumn {
            items(notificaciones) { notif ->
                TarjetaCmq(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        // Tocar la tarjeta la marca como leída (la UI solo avisa, el ViewModel guarda el cambio).
                        .clickable { onLeida(notif.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        // Las no leídas se destacan con ícono de color; las leídas quedan en gris.
                        if (notif.leida) {
                            IconoCircular(
                                Icons.Default.MarkEmailRead,
                                fondo = MaterialTheme.colorScheme.surfaceContainerHigh,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            IconoCircular(Icons.Default.Notifications)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                notif.mensaje,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (notif.leida) FontWeight.Normal else FontWeight.SemiBold
                            )
                            Text(notif.fecha, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        // Punto de color solo en las no leídas.
                        if (!notif.leida) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificacionesScreenPreview() {
    ListaNotificaciones(
        listOf(
            Notificacion(2, "Tu documento Contrato fue rechazado", "2026-12-01", destinatarioId = 2),
            Notificacion(1, "Tu documento Certificado fue aprobado", "2026-11-30", leida = true, destinatarioId = 2)
        ),
        onLeida = {}
    )
}
