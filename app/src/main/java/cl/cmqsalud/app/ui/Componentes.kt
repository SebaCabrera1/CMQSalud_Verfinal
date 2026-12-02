package cl.cmqsalud.app.ui

import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import cl.cmqsalud.app.model.MAX_COMENTARIO_REVISION
import cl.cmqsalud.app.model.validarComentarioRevision
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.cmqsalud.app.ui.theme.*

/** Tarjeta con el estilo de la app: fondo de superficie, borde suave y esquinas redondeadas. */
@Composable
fun TarjetaCmq(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

/** Ícono dentro de un círculo de color: se usa en menú, listas y encabezados. */
@Composable
fun IconoCircular(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    fondo: Color = MaterialTheme.colorScheme.primaryContainer,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    tamano: Int = 44
) {
    Box(
        modifier = modifier.size(tamano.dp).background(fondo, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size((tamano * 0.5).dp))
    }
}

/** Título + descripción corta al inicio de cada pantalla. */
@Composable
fun EncabezadoSeccion(
    titulo: String,
    subtitulo: String? = null,
    icono: ImageVector? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        if (icono != null) {
            IconoCircular(icono)
            Spacer(Modifier.width(12.dp))
        }
        Column {
            Text(titulo, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            if (subtitulo != null) {
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Insignia de color según el estado ("Pendiente", "Aprobado/a", "Rechazado/a"...). */
@Composable
fun EstadoChip(estado: String, modifier: Modifier = Modifier) {
    val oscuro = isSystemInDarkTheme()
    val e = estado.lowercase()
    val (icono, fondo, texto) = when {
        e.startsWith("pend") -> Triple(Icons.Default.Schedule, if (oscuro) AvisoFondoOscuro else AvisoFondo, if (oscuro) AvisoTextoOscuro else AvisoTexto)
        e.startsWith("aprob") || e.startsWith("valid") -> Triple(Icons.Default.CheckCircle, if (oscuro) ExitoFondoOscuro else ExitoFondo, if (oscuro) ExitoTextoOscuro else ExitoTexto)
        e.startsWith("rechaz") -> Triple(Icons.Default.Cancel, if (oscuro) ErrorFondoOscuro else ErrorFondo, if (oscuro) ErrorTextoOscuro else ErrorTexto)
        else -> Triple(Icons.Default.Info, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    }
    Surface(shape = CircleShape, color = fondo, contentColor = texto, modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(estado, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Mensaje centrado con ícono para listas vacías o secciones sin acceso. */
@Composable
fun EstadoVacio(icono: ImageVector, mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconoCircular(
            icono,
            fondo = MaterialTheme.colorScheme.surfaceContainerHigh,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            tamano = 72
        )
        Spacer(Modifier.height(12.dp))
        Text(
            mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Diálogo reutilizable que pide un comentario OPCIONAL antes de aprobar o rechazar algo
 * (documentos y solicitudes). Se puede confirmar con el campo vacío; solo se bloquea si
 * el texto supera el máximo permitido (ver [validarComentarioRevision]).
 *
 * @param detalle texto que identifica lo que se está revisando (tipo de documento, solicitud...).
 * @param aprobando true = acción de aprobar; false = rechazar (cambia título, ícono y botón).
 */
@Composable
fun DialogoComentarioRevision(
    titulo: String,
    detalle: String,
    aprobando: Boolean,
    onCancelar: () -> Unit,
    onConfirmar: (String) -> Unit
) {
    var comentario by remember { mutableStateOf("") }
    val error = validarComentarioRevision(comentario)

    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(if (aprobando) Icons.Default.CheckCircle else Icons.Default.Cancel, contentDescription = null) },
        title = { Text(titulo) },
        text = {
            Column {
                Text(detalle, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it },
                    label = { Text("Comentario (opcional)") },
                    isError = error != null,
                    supportingText = { Text(error ?: "${comentario.length}/$MAX_COMENTARIO_REVISION") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmar(comentario) }, enabled = error == null) {
                Text(if (aprobando) "Aprobar" else "Rechazar")
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Recuadro que muestra el comentario que dejó el revisor (solo se dibuja si hay texto). */
@Composable
fun ComentarioRevision(texto: String, modifier: Modifier = Modifier) {
    if (texto.isBlank()) return
    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = modifier) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.Top) {
            Icon(
                Icons.AutoMirrored.Filled.Comment,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(6.dp))
            Text("Revisión: $texto", style = MaterialTheme.typography.bodySmall)
        }
    }
}
