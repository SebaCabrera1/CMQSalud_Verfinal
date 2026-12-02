package cl.cmqsalud.app.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Upload
import androidx.compose.ui.draw.clip

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import cl.cmqsalud.app.model.Documento
import cl.cmqsalud.app.model.Usuario
import cl.cmqsalud.app.viewmodel.DocumentosViewModel

// Opciones fijas del selector de tipo (en una versión real vendrían de una tabla).
private val tiposDocumento = listOf("Certificado", "Contrato", "Capacitación")

/**
 * RF02 — Subir documento: tipo (obligatorio), comentario (máx. 200) y evidencia
 * opcional tomada con la cámara (recurso nativo). Roles que la usan: Funcionario, Jefatura, Administrativo y RRHH.
 * Las validaciones viven en el ViewModel (validarCamposDocumento); aquí solo se
 * muestran los errores. El documento se guarda en Room a nombre de [usuario].
 *
 * @param viewModel estado del formulario y acceso a Room (vía Repository).
 * @param usuario usuario autenticado; queda como dueño del documento.
 * @param onDocumentoGuardado callback al NavHost (auditoría + navegar a Mis documentos).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubirDocumentoScreen(
    viewModel: DocumentosViewModel,
    usuario: Usuario,
    onDocumentoGuardado: (Documento) -> Unit
) {
    val uiState = viewModel.uiState
    // Estado puramente visual (menú abierto/cerrado): vive aquí y no en el ViewModel; remember lo conserva entre recomposiciones.
    var expanded by remember { mutableStateOf(false) }

    // Mensaje visual sobre la cámara (cancelada o ausente). Es estado solo de UI: vive aquí.
    var avisoCamara by remember { mutableStateOf<String?>(null) }

    // RF02 (recurso nativo: cámara) — abre la app de cámara del teléfono y
    // recibe la foto directamente como Bitmap, sin manejar archivos a mano.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            avisoCamara = null
            viewModel.onFotoCapturada(bitmap)
        } else {
            // La persona cerró la cámara sin tomar foto: se avisa en vez de no hacer nada.
            avisoCamara = "No se tomó ninguna foto"
        }
    }

    // Abre la cámara capturando el caso "no hay app de cámara" (ActivityNotFoundException).
    fun abrirCamara() {
        try {
            cameraLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            avisoCamara = "Este dispositivo no tiene cámara disponible"
        }
    }

    // PERMISO EN TIEMPO DE EJECUCIÓN: CAMERA es un permiso "peligroso", así que Android
    // muestra un diálogo al usuario. Este launcher recibe la respuesta (true = concedido).
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            avisoCamara = null
            abrirCamara()
        } else {
            avisoCamara = "Permiso de cámara denegado. Actívalo en Ajustes para tomar fotos"
        }
    }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        EncabezadoSeccion(
            titulo = "Subir documento",
            subtitulo = "Completa los datos y envíalo a revisión",
            icono = Icons.Default.Upload
        )
        Spacer(Modifier.height(16.dp))

        // Selector de tipo de documento (dropdown)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = uiState.tipo,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo de documento") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                isError = uiState.tipoError != null,
                supportingText = { uiState.tipoError?.let { Text(it) } },
                // menuAnchor: le dice al menú desplegable desde qué campo debe abrirse.
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                tiposDocumento.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo) },
                        onClick = {
                            viewModel.onTipoChange(tipo)
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.comentario,
            onValueChange = viewModel::onComentarioChange,
            label = { Text("Comentario (opcional)") },
            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
            isError = uiState.comentarioError != null,
            supportingText = { uiState.comentarioError?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // RF02 — una de las opciones para adjuntar evidencia del documento
        // es tomar una foto con la cámara del dispositivo.
        Text("Evidencia (opcional)", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                // Si el permiso ya está concedido se abre la cámara; si no, se pide (aparece el diálogo del sistema).
                val concedido = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (concedido) abrirCamara() else permisoLauncher.launch(Manifest.permission.CAMERA)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (uiState.fotoCapturada == null) "Tomar foto con la cámara" else "Tomar otra foto")
        }

        // ANIMACIÓN 1: aviso de cámara que aparece/desaparece con fundido + expansión vertical.
        AnimatedVisibility(
            visible = avisoCamara != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                avisoCamara ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // ANIMACIÓN 2: la vista previa de la foto aparece suavemente al tomarla y se pliega al quitarla.
        // AnimatedVisibility anima la entrada/salida según `visible`. El let interno lee el bitmap
        // (asImageBitmap convierte Bitmap a lo que Compose dibuja).
        AnimatedVisibility(
            visible = uiState.fotoCapturada != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            uiState.fotoCapturada?.let { bitmap ->
                Column {
                    Spacer(Modifier.height(8.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto del documento",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                    TextButton(onClick = { viewModel.onFotoCapturada(null) }) {
                        Text("Quitar foto")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            // El ViewModel valida y guarda en Room (corrutina); onExito se ejecuta recién cuando ya se guardó.
            onClick = { viewModel.guardarDocumento(usuario, onExito = onDocumentoGuardado) },
            // Mientras se guarda se deshabilita para evitar doble envío.
            enabled = !uiState.guardando,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Enviar documento")
        }

        // ANIMACIÓN 3: indicador de carga que aparece (fundido) solo mientras Room guarda.
        AnimatedVisibility(visible = uiState.guardando, enter = fadeIn(), exit = fadeOut()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
