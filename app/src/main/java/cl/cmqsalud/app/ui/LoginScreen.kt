package cl.cmqsalud.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import cl.cmqsalud.app.ui.theme.BrandGradient
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.cmqsalud.app.R
import cl.cmqsalud.app.viewmodel.LoginViewModel

/**
 * RF01 — Pantalla de inicio de sesión (primera pantalla de la app).
 * Todos los roles pasan por aquí; el rol del usuario encontrado decide después
 * qué ve en el menú.
 *
 * @param viewModel guarda correo, contraseña y errores, y valida las credenciales.
 * @param onLoginExitoso se llama solo si el login fue válido; NavHost registra la
 *        auditoría y navega al menú.
 */
/**
 * RF01 — Pantalla de inicio de sesión (punto de entrada de la app).
 * Muestra correo y contraseña; NO valida nada por sí misma: cada cambio y el clic
 * se envían a LoginViewModel, que valida y decide quién es el usuario autenticado.
 *
 * @param viewModel dueño del estado del formulario (por defecto lo crea Compose con viewModel()).
 * @param onLoginExitoso callback hacia CmqSaludNavHost, que registra la auditoría y navega al menú.
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    onLoginExitoso: () -> Unit
) {
    // Estado observable (correo, contraseña, errores, usuario autenticado).
    // Lee el estado actual; como es mutableStateOf, Compose redibuja al cambiar.
    val uiState = viewModel.uiState

    // Solo la interfaz: mostrar u ocultar la contraseña no toca al ViewModel.
    var verPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        // Cabecera de marca con degradado.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(BrandGradient)
                .padding(top = 32.dp, bottom = 36.dp, start = 24.dp, end = 24.dp)
        ) {
            // Logo de la app (vector en res/drawable/logo_cmq_salud.xml).
            Image(
                painter = painterResource(R.drawable.logo_cmq_salud),
                contentDescription = "Logo de CMQ Salud",
                modifier = Modifier.size(96.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text("CMQ Salud", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            Text(
                "Gestión documental de funcionarios",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }

        // Formulario dentro de una tarjeta.
        TarjetaCmq(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp).fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Ingresa con tu cuenta institucional",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    // Cada tecla se envía al ViewModel; el campo siempre refleja el estado.
                    value = uiState.correo,
                    onValueChange = viewModel::onCorreoChange,
                    label = { Text("Correo institucional") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    isError = uiState.correoError != null,
                    // Mensaje de error bajo el campo (formato inválido o usuario no registrado).
                    supportingText = { uiState.correoError?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { verPassword = !verPassword }) {
                            Icon(
                                if (verPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (verPassword) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    singleLine = true,
                    isError = uiState.passwordError != null,
                    supportingText = { uiState.passwordError?.let { Text(it) } },
                    // Oculta lo escrito con puntos, salvo que el usuario pida verla.
                    visualTransformation = if (verPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    // La pantalla no valida nada: el ViewModel decide y solo avisa si salió bien.
                    onClick = { viewModel.iniciarSesion(onExito = onLoginExitoso) },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Iniciar sesión", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Text(
            "Corporación Municipal de Quilpué · Área Salud",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
    }
}

// Vista previa para Android Studio (no se usa en la app real).
// Vista previa para Android Studio (no se usa en la app real).
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(viewModel = LoginViewModel(), onLoginExitoso = {})
}
