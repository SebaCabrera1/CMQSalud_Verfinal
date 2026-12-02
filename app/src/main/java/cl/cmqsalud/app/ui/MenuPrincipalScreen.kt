package cl.cmqsalud.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import cl.cmqsalud.app.ui.theme.BrandGradient
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.cmqsalud.app.R
import cl.cmqsalud.app.model.Usuario

/**
 * RF01/RF09 — Un acceso del menú, asociado a una ruta de navegación.
 */
private data class AccesoMenu(
    val titulo: String,
    val icono: ImageVector,
    val ruta: String,
    val descripcion: String = ""
)

/**
 * Qué accesos ve cada rol. Esta tabla es la implementación concreta
 * del control de acceso (RNF02) definido en el alcance del proyecto.
 */
private fun accesosParaRol(rol: String): List<AccesoMenu> = when (rol) {
    "Funcionario" -> listOf(
        AccesoMenu("Subir documento", Icons.Default.Upload, "subir_documento", "Envía un certificado, contrato u otro documento"),
        AccesoMenu("Mis documentos", Icons.Default.Description, "mis_documentos", "Revisa el estado de tus documentos"),
        AccesoMenu("Mis capacitaciones", Icons.Default.School, "capacitaciones", "Registra y consulta cursos realizados"),
        AccesoMenu("Notificaciones", Icons.Default.Notifications, "notificaciones", "Avisos sobre tus documentos y trámites")
    )
    // Administrativo, Jefatura y RRHH también suben documentos propios y reciben notificaciones.
    "Administrativo" -> listOf(
        AccesoMenu("Subir documento", Icons.Default.Upload, "subir_documento", "Envía un certificado, contrato u otro documento"),
        AccesoMenu("Mis documentos", Icons.Default.Description, "mis_documentos", "Revisa el estado de tus documentos"),
        AccesoMenu("Validar documentos", Icons.Default.Checklist, "validar_documentos", "Aprueba o rechaza documentos pendientes"),
        AccesoMenu("Documentos de funcionarios", Icons.Default.Description, "documentos_funcionarios", "Busca los documentos de todo el personal"),
        AccesoMenu("Notificaciones", Icons.Default.Notifications, "notificaciones", "Avisos sobre tus documentos y trámites")
    )
    "Jefatura" -> listOf(
        AccesoMenu("Subir documento", Icons.Default.Upload, "subir_documento", "Envía un certificado, contrato u otro documento"),
        AccesoMenu("Mis documentos", Icons.Default.Description, "mis_documentos", "Revisa el estado de tus documentos"),
        AccesoMenu("Solicitudes", Icons.Default.Checklist, "solicitudes", "Revisa permisos y solicitudes del equipo"),
        AccesoMenu("Notificaciones", Icons.Default.Notifications, "notificaciones", "Avisos sobre tus documentos y trámites")
    )
    "Administrador" -> listOf(
        AccesoMenu("Gestión de usuarios", Icons.Default.People, "usuarios", "Administra cuentas y roles de acceso")
    )
    "TI" -> listOf(
        AccesoMenu("Historial de auditoría", Icons.Default.History, "auditoria", "Consulta quién hizo qué y cuándo")
    )
    "RRHH" -> listOf(
        AccesoMenu("Subir documento", Icons.Default.Upload, "subir_documento", "Envía un certificado, contrato u otro documento"),
        AccesoMenu("Mis documentos", Icons.Default.Description, "mis_documentos", "Revisa el estado de tus documentos"),
        AccesoMenu("Antecedentes laborales", Icons.Default.People, "antecedentes", "Consulta datos laborales del personal"),
        AccesoMenu("Capacitaciones", Icons.Default.School, "capacitaciones", "Registra y consulta cursos realizados"),
        AccesoMenu("Notificaciones", Icons.Default.Notifications, "notificaciones", "Avisos sobre tus documentos y trámites")
    )
    else -> emptyList() // rol desconocido: sin accesos (mínimo privilegio)
}

/**
 * Rutas que un rol puede abrir. Es la MISMA tabla del menú, así lo que no
 * aparece en el menú tampoco se puede abrir (la usa CmqSaludNavHost como guardia).
 */
fun rutasPermitidasParaRol(rol: String): Set<String> =
    accesosParaRol(rol).map { it.ruta }.toSet()

/**
 * RF09 — Menú principal personalizado por rol.
 * Muestra solo los accesos que devuelve accesosParaRol(), así cada perfil ve
 * únicamente lo que le corresponde (principio de mínimo privilegio).
 *
 * @param usuario usuario autenticado; su rol define qué tarjetas aparecen.
 * @param onNavegar se invoca con la ruta elegida; NavHost hace la navegación real.
 */
/**
 * RF01/RF09 — Menú principal: muestra solo los accesos que corresponden al rol
 * del usuario autenticado (ver accesosParaRol). Es la primera capa de control de
 * acceso; la segunda es la guardia de rutas de CmqSaludNavHost.
 *
 * @param usuario usuario autenticado (nombre para el saludo y rol para filtrar accesos).
 * @param onNavegar callback hacia el NavHost con la ruta elegida; la pantalla no navega sola.
 */
@Composable
fun MenuPrincipalScreen(
    usuario: Usuario,
    onNavegar: (String) -> Unit,
    // Cierra la sesión; el NavHost decide qué limpiar y a dónde volver.
    onCerrarSesion: () -> Unit = {},
    // Notificaciones sin leer de este usuario; se muestra como insignia sobre el ícono de notificaciones.
    notificacionesSinLeer: Int = 0
) {
    // Se calcula la lista de accesos según el rol del usuario.
    val accesos = accesosParaRol(usuario.rol)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Encabezado de bienvenida: logo, nombre y rol (para confirmar con qué perfil se entró).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(BrandGradient)
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo_cmq_salud),
                    contentDescription = "Logo de CMQ Salud",
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Bienvenido/a", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    Text(usuario.nombre, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f), contentColor = Color.White) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(usuario.rol, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("¿Qué quieres hacer?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))

        // Una tarjeta clicable por cada acceso permitido para este rol.
        accesos.forEachIndexed { indice, acceso ->
            val (fondo, color) = coloresDeAcceso(indice)
            TarjetaCmq(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        // Al tocar, se pide navegar a la ruta; NavHost además verifica el permiso.
                        .clickable { onNavegar(acceso.ruta) }
                        .padding(14.dp)
                ) {
                    // La insignia con el número de no leídas solo aparece si hay pendientes.
                    if (acceso.ruta == "notificaciones" && notificacionesSinLeer > 0) {
                        BadgedBox(badge = { Badge { Text("$notificacionesSinLeer") } }) {
                            IconoCircular(acceso.icono, fondo = fondo, color = color, tamano = 48)
                        }
                    } else {
                        IconoCircular(acceso.icono, fondo = fondo, color = color, tamano = 48)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        // El contador también queda en el texto: sigue siendo visible para lectores de pantalla.
                        val titulo = if (acceso.ruta == "notificaciones" && notificacionesSinLeer > 0) {
                            "${acceso.titulo} ($notificacionesSinLeer)"
                        } else acceso.titulo
                        Text(titulo, style = MaterialTheme.typography.titleMedium)
                        if (acceso.descripcion.isNotBlank()) {
                            Text(
                                acceso.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        // Cerrar sesión: disponible para todos los roles, al final del menú.
        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Cerrar sesión")
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Colores de ícono que se alternan entre las tarjetas para distinguir las opciones. */
@Composable
private fun coloresDeAcceso(indice: Int): Pair<Color, Color> = when (indice % 4) {
    0 -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    1 -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    2 -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
}

// Vista previa para Android Studio (no se usa en la app real).
@Preview(showBackground = true)
@Composable
fun MenuPrincipalScreenPreview() {
    MenuPrincipalScreen(
        usuario = Usuario(1, "Constanza Díaz", "constanza.diaz@cmq.cl", "Administrativo"),
        onNavegar = {}
    )
}
