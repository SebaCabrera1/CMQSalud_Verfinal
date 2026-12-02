package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.cmqsalud.app.viewmodel.CapacitacionesViewModel

/**
 * RF10 — Registro de capacitaciones y su estado de validación.
 * Roles que la usan: Funcionario y RRHH.
 *
 * Es un formulario con dos validaciones (nombre obligatorio y horas numéricas
 * mayores que 0) que viven en el ViewModel; aquí solo se muestran los errores.
 */
@Composable
fun CapacitacionesScreen(
    viewModel: CapacitacionesViewModel = viewModel()
) {
    // Estado del formulario y de la lista, observado por Compose.
    val uiState = viewModel.uiState

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Mis capacitaciones",
            subtitulo = "Registra los cursos que has realizado",
            icono = Icons.Default.School
        )
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            // Patrón de formulario en Compose: el campo muestra el valor del estado y
            // cada cambio vuelve al ViewModel (el estado es la única fuente de verdad).
            value = uiState.nombreCurso,
            onValueChange = viewModel::onNombreCursoChange,
            label = { Text("Nombre del curso") },
            leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
            // Si hay mensaje de error, el campo se pinta en rojo y se muestra el texto debajo.
            isError = uiState.nombreCursoError != null,
            supportingText = { uiState.nombreCursoError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = uiState.horas,
            onValueChange = viewModel::onHorasChange,
            label = { Text("Horas") },
            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
            isError = uiState.horasError != null,
            supportingText = { uiState.horasError?.let { Text(it) } },
            // Teclado numérico: ayuda al usuario, pero la validación real está en el ViewModel.
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            // El botón no valida: delega todo en el ViewModel.
            onClick = { viewModel.registrarCapacitacion() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Registrar capacitación")
        }

        Spacer(Modifier.height(20.dp))

        // La lista solo aparece cuando ya hay capacitaciones registradas.
        if (uiState.capacitaciones.isNotEmpty()) {
            Text("Registradas", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(uiState.capacitaciones) { c ->
                    TarjetaCmq(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoCircular(Icons.Default.School)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.nombreCurso, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${c.horas} horas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            EstadoChip(c.estadoValidacion)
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
fun CapacitacionesScreenPreview() {
    CapacitacionesScreen(viewModel = CapacitacionesViewModel())
}
