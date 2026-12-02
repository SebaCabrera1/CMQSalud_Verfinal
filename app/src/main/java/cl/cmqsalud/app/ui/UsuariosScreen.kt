package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.viewmodel.UsuariosViewModel
import cl.cmqsalud.app.viewmodel.rolesDisponibles

/** RF09 — Gestión de usuarios y roles (solo Administrador). */
@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel,
    usuarioActual: Usuario,
    onRolCambiado: (Usuario) -> Unit = {}
) {
    val uiState = viewModel.uiState

    Column(Modifier.padding(16.dp).fillMaxWidth()) {
        EncabezadoSeccion(
            titulo = "Gestión de usuarios",
            subtitulo = "${uiState.usuarios.size} cuentas · toca el rol para cambiarlo",
            icono = Icons.Default.People
        )
        Spacer(Modifier.height(14.dp))
        uiState.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
        }
        LazyColumn {
            items(uiState.usuarios) { u ->
                // remember dentro del item: cada tarjeta recuerda por separado si su menú está abierto.
                var abierto by remember { mutableStateOf(false) }
                TarjetaCmq(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(Icons.Default.Person)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(u.correo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            // Box agrupa el chip y su DropdownMenu para que el menú se despliegue justo bajo el chip.
                            Box {
                                AssistChip(
                                    onClick = { abierto = true },
                                    label = { Text("Rol: ${u.rol}") },
                                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )
                                DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                                    rolesDisponibles.forEach { rol ->
                                        DropdownMenuItem(
                                            text = { Text(rol) },
                                            onClick = {
                                                abierto = false
                                                // El ViewModel valida (no tu propio rol, rol válido); onRolCambiado deja el rastro en auditoría.
                                                viewModel.cambiarRol(usuarioActual.id, u.id, rol, onRolCambiado)
                                            }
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
}
