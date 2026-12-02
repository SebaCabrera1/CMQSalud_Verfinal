package cl.cmqsalud.app.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import cl.cmqsalud.app.R
import cl.cmqsalud.app.ui.EstadoVacio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.cmqsalud.app.model.contarNoLeidas
import cl.cmqsalud.app.model.mensajeDeRevision
import cl.cmqsalud.app.model.destinatariosDeDocumentoNuevo
import cl.cmqsalud.app.ui.AntecedentesLaboralesScreen
import cl.cmqsalud.app.ui.AuditoriaScreen
import cl.cmqsalud.app.ui.BandejaSolicitudesScreen
import cl.cmqsalud.app.ui.CapacitacionesScreen
import cl.cmqsalud.app.ui.LoginScreen
import cl.cmqsalud.app.ui.MenuPrincipalScreen
import cl.cmqsalud.app.ui.MisDocumentosScreen
import cl.cmqsalud.app.ui.NotificacionesScreen
import cl.cmqsalud.app.ui.rutasPermitidasParaRol
import cl.cmqsalud.app.ui.SubirDocumentoScreen
import cl.cmqsalud.app.ui.UsuariosScreen
import cl.cmqsalud.app.ui.ValidarDocumentosScreen
import cl.cmqsalud.app.viewmodel.AuditoriaViewModel
import cl.cmqsalud.app.viewmodel.DocumentosViewModel
import cl.cmqsalud.app.viewmodel.LoginViewModel
import cl.cmqsalud.app.viewmodel.NotificacionesViewModel
import cl.cmqsalud.app.viewmodel.UsuariosViewModel

/**
 * Grafo de navegación y "cableado" de toda la app.
 *
 * Hace tres cosas:
 *  1. Crea UNA vez los ViewModels compartidos (así los datos sobreviven al navegar).
 *  2. Define las rutas (pantallas) y decide qué rol puede abrir cada una (guardia de rutas).
 *  3. Conecta las pantallas entre sí mediante callbacks: por ejemplo, validar un
 *     documento registra auditoría (RF06) y crea una notificación (RF08), sin que las
 *     pantallas se conozcan entre ellas.
 */
@Composable
fun CmqSaludNavHost() {
    // Controlador que ejecuta las navegaciones; rememberNavController lo conserva entre recomposiciones.
    val navController = rememberNavController()
    // ViewModels compartidos a nivel de NavHost: sobreviven mientras
    // naveguemos entre pantallas, sin perder su estado.
    val loginViewModel: LoginViewModel = viewModel()
    val documentosViewModel: DocumentosViewModel = viewModel()
    val auditoriaViewModel: AuditoriaViewModel = viewModel()
    val notificacionesViewModel: NotificacionesViewModel = viewModel()
    val usuariosViewModel: UsuariosViewModel = viewModel()
    // Todas las notificaciones (desde Room); de aquí sale el contador de no leídas del menú.
    val todasLasNotificaciones by notificacionesViewModel.notificaciones.collectAsStateWithLifecycle()
    // El login valida contra el directorio que gestiona el Administrador (RF09).
    loginViewModel.directorio = { usuariosViewModel.uiState.usuarios }

    // Guardia de rutas: solo se abre lo que el rol del usuario autenticado
    // tiene en su menú (misma tabla que MenuPrincipalScreen).
    fun tienePermiso(ruta: String): Boolean {
        val rol = loginViewModel.uiState.usuarioAutenticado?.rol ?: return false
        return ruta in rutasPermitidasParaRol(rol)
    }

    // La app arranca en "login"; cada composable("ruta") declara una pantalla.
    // Barra superior de marca (logo + nombre + flecha de volver). No aparece en el login ni cambia ninguna ruta.
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(
        topBar = {
            if (rutaActual != null && rutaActual != "login") {
                BarraSuperiorCmq(
                    puedeVolver = rutaActual != "menu_principal",
                    onVolver = { navController.popBackStack() }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = Modifier.padding(innerPadding)
    ) {
        composable("login") {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginExitoso = {
                    // RF11 — registra el inicio de sesión como primer evento de auditoría/acceso
                    val usuario = loginViewModel.uiState.usuarioAutenticado
                    auditoriaViewModel.registrar(
                        usuario = usuario?.nombre ?: "Desconocido",
                        accion = "Inició sesión",
                        entidadAfectada = "Sistema"
                    )
                    navController.navigate("menu_principal") {
                        // Saca el login de la pila: con el botón Atrás no se vuelve al formulario con la sesión abierta.
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("menu_principal") {
            val usuario = loginViewModel.uiState.usuarioAutenticado
            if (usuario != null) {
                MenuPrincipalScreen(
                    usuario = usuario,
                    onNavegar = { ruta -> navController.navigate(ruta) },
                    notificacionesSinLeer = contarNoLeidas(todasLasNotificaciones, usuario.id),
                    onCerrarSesion = {
                        // 1) Se deja constancia en auditoría ANTES de borrar al usuario.
                        auditoriaViewModel.registrar(
                            usuario = usuario.nombre,
                            accion = "Cerró sesión",
                            entidadAfectada = "Sistema"
                        )
                        // 2) Se limpia la sesión y el formulario de documentos.
                        loginViewModel.cerrarSesion()
                        documentosViewModel.limpiarFormulario()
                        // 3) Se vuelve al login vaciando TODA la pila: con Atrás no se regresa a pantallas del usuario anterior.
                        navController.navigate("login") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
        composable("subir_documento") {
            // Patrón repetido en cada ruta protegida: sin permiso se muestra SinPermiso() y no se dibuja la pantalla.
            if (!tienePermiso("subir_documento")) return@composable SinPermiso()
            // Si por alguna razón no hay sesión, no se dibuja nada (nunca se asume un usuario por defecto).
            val usuario = loginViewModel.uiState.usuarioAutenticado ?: return@composable
            SubirDocumentoScreen(
                viewModel = documentosViewModel,
                usuario = usuario,
                onDocumentoGuardado = { documento ->
                    // RF06 — registra quién subió qué documento y cuándo
                    auditoriaViewModel.registrar(
                        usuario = usuario.nombre,
                        accion = "Subió documento",
                        entidadAfectada = documento.tipo
                    )
                    // RF08 — avisa a los Administrativos que hay un documento nuevo por revisar
                    destinatariosDeDocumentoNuevo(usuariosViewModel.uiState.usuarios, usuario).forEach { admin ->
                        notificacionesViewModel.notificar(
                            admin.id,
                            "Nuevo documento por revisar: \"${documento.tipo}\" de ${usuario.nombre}"
                        )
                    }
                    navController.navigate("mis_documentos")
                }
            )
        }
        composable("mis_documentos") {
            if (!tienePermiso("mis_documentos")) return@composable SinPermiso()
            val usuario = loginViewModel.uiState.usuarioAutenticado ?: return@composable
            MisDocumentosScreen(viewModel = documentosViewModel, usuario = usuario)
        }
        // Solo el Administrativo: lista los documentos de todos para revisarlos y buscarlos (RF04).
        composable("documentos_funcionarios") {
            if (!tienePermiso("documentos_funcionarios")) return@composable SinPermiso()
            val usuario = loginViewModel.uiState.usuarioAutenticado ?: return@composable
            MisDocumentosScreen(viewModel = documentosViewModel, usuario = usuario, verTodos = true)
        }
        composable("solicitudes") {
            if (!tienePermiso("solicitudes")) return@composable SinPermiso()
            val usuario = loginViewModel.uiState.usuarioAutenticado
            BandejaSolicitudesScreen(
                onAccionRegistrada = { solicitud, accion ->
                    // RF06 — registra quién aprobó/rechazó qué solicitud y cuándo
                    auditoriaViewModel.registrar(
                        usuario = usuario?.nombre ?: "Desconocido",
                        accion = accion,
                        entidadAfectada = "${solicitud.tipo} de ${solicitud.nombreFuncionario}"
                    )
                }
            )
        }
        composable("validar_documentos") {
            if (!tienePermiso("validar_documentos")) return@composable SinPermiso()
            val usuario = loginViewModel.uiState.usuarioAutenticado
            ValidarDocumentosScreen(
                viewModel = documentosViewModel,
                usuario = usuario,
                onAccionRegistrada = { documento, accion ->
                    // RF06 — registra quién validó qué documento y cuándo
                    auditoriaViewModel.registrar(
                        usuario = usuario?.nombre ?: "Desconocido",
                        accion = accion,
                        entidadAfectada = documento.tipo
                    )
                    // RF08 — avisa al funcionario que su documento cambió de estado
                    notificacionesViewModel.notificar(
                        documento.propietarioId,
                        mensajeDeRevision(documento)
                    )
                }
            )
        }
        composable("usuarios") {
            if (!tienePermiso("usuarios")) return@composable SinPermiso()
            val admin = loginViewModel.uiState.usuarioAutenticado ?: return@composable
            UsuariosScreen(
                viewModel = usuariosViewModel,
                usuarioActual = admin,
                onRolCambiado = { u ->
                    auditoriaViewModel.registrar(
                        usuario = admin.nombre,
                        accion = "Cambió rol a ${u.rol}",
                        entidadAfectada = u.nombre
                    )
                }
            )
        }
        composable("auditoria") {
            if (!tienePermiso("auditoria")) return@composable SinPermiso()
            AuditoriaScreen(viewModel = auditoriaViewModel)
        }
        composable("antecedentes") {
            if (!tienePermiso("antecedentes")) return@composable SinPermiso()
            AntecedentesLaboralesScreen()
        }
        composable("capacitaciones") {
            if (!tienePermiso("capacitaciones")) return@composable SinPermiso()
            CapacitacionesScreen()
        }
        composable("notificaciones") {
            if (!tienePermiso("notificaciones")) return@composable SinPermiso()
            val usuario = loginViewModel.uiState.usuarioAutenticado ?: return@composable
            NotificacionesScreen(viewModel = notificacionesViewModel, usuario = usuario)
        }
    }
    }
}

// Mensaje simple para quien intenta abrir una sección que su rol no permite.
@Composable
private fun SinPermiso() {
    EstadoVacio(Icons.Default.Lock, "No tienes permiso para acceder a esta sección.")
}

// Barra superior común a todas las pantallas (excepto el login).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperiorCmq(puedeVolver: Boolean, onVolver: () -> Unit) {
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.logo_cmq_salud),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("CMQ Salud", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            navigationIcon = {
                if (puedeVolver) {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
