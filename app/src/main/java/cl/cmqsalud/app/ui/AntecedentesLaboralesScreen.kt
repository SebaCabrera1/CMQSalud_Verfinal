package cl.cmqsalud.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.cmqsalud.app.viewmodel.AntecedentesViewModel

/**
 * RF07 — RR.HH. consulta antecedentes laborales de los funcionarios.
 * Pantalla de solo lectura: no modifica datos, solo busca y muestra.
 */
@Composable
fun AntecedentesLaboralesScreen(
    viewModel: AntecedentesViewModel = viewModel()
) {
    // Estado observable del ViewModel: al cambiar (p. ej. el texto de búsqueda),
    // Compose vuelve a dibujar solo lo que depende de él.
    val uiState = viewModel.uiState

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Antecedentes laborales",
            subtitulo = "Datos del personal de la corporación",
            icono = Icons.Default.People
        )
        Spacer(Modifier.height(14.dp))

        // Campo de búsqueda: cada tecla se envía al ViewModel (onBusquedaChange),
        // que actualiza el estado y recalcula la lista filtrada.
        OutlinedTextField(
            value = uiState.busqueda,
            onValueChange = viewModel::onBusquedaChange,
            label = { Text("Buscar funcionario") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        // La lista ya viene filtrada por nombre desde el estado (no se filtra en la UI).
        val funcionarios = uiState.funcionariosFiltrados
        if (funcionarios.isEmpty()) {
            EstadoVacio(Icons.Default.Search, "No se encontraron funcionarios.")
        } else {
            // LazyColumn dibuja solo las filas visibles: eficiente para listas largas.
            LazyColumn {
                items(funcionarios) { f ->
                    TarjetaCmq(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoCircular(Icons.Default.Person)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(f.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${f.cargo} · ${f.centroSalud}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "${f.tipoContrato} · ingreso ${f.fechaIngreso}",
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
}

// Vista previa para Android Studio (no se usa en la app real).
@Preview(showBackground = true)
@Composable
fun AntecedentesLaboralesScreenPreview() {
    AntecedentesLaboralesScreen(viewModel = AntecedentesViewModel())
}
