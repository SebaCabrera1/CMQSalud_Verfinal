# CMQ Salud — Documentación técnica

## 1. Arquitectura

La app sigue **MVVM** con una capa de datos separada:

```
Pantalla (Compose)  →  ViewModel  →  Repository  →  DAO  →  Room / SQLite
        ▲                                                         │
        └──────────── Flow → StateFlow → collectAsStateWithLifecycle ◄┘
```

| Capa | Responsabilidad | Qué NO debe hacer |
|---|---|---|
| `ui/` (Compose) | Dibujar el estado y emitir eventos del usuario | Validar, guardar o consultar Room |
| `viewmodel/` | Mantener el estado de la pantalla y coordinar acciones | Conocer SQL o el DAO |
| `data/repository/` | Ofrecer operaciones de datos con clases de dominio | Conocer la UI |
| `data/local/` | Definir tablas, consultas y la base de datos Room | Contener reglas de negocio |
| `model/` | Clases de dominio y reglas puras (validaciones, visibilidad) | Depender de Android |

**Por qué se separa así:** la UI queda reemplazable, la lógica se puede probar sin Android y un cambio de almacenamiento solo afecta a `data/`.

## 2. Dos formas de manejar estado

El proyecto usa dos patrones, según de dónde vengan los datos:

1. **Estado de formulario en memoria** (login, subir documento, capacitaciones...): el ViewModel guarda un `data class ...UiState` en `var uiState by mutableStateOf(...)` con `private set`. La pantalla lee `uiState`; solo el ViewModel lo modifica, con `uiState.copy(...)`. Compose recompone cuando cambia.
2. **Datos persistentes** (documentos): Room expone un `Flow<List<...>>`; el ViewModel lo convierte en `StateFlow` con `stateIn(viewModelScope, WhileSubscribed(5_000), emptyList())`; la pantalla lo observa con `collectAsStateWithLifecycle()`.

Los ViewModels compartidos entre pantallas se crean **una vez en `CmqSaludNavHost`** con `viewModel()` y se pasan a cada pantalla, para que el estado sobreviva a la navegación.

## 3. Modelo de datos

### Clases de dominio (`model/`)

| Clase | Campos principales | RF |
|---|---|---|
| `Usuario` | id, nombre, correo, rol | RF01, RF09 |
| `Documento` | id, tipo, comentario, fecha, estado, tieneFoto, propietarioId, propietarioNombre | RF02–RF04 |
| `Solicitud` | id, tipo, nombreFuncionario, estado... | RF05 |
| `RegistroAuditoria` | id, usuario, accion, entidadAfectada, fechaHora | RF06, RF11 |
| `Funcionario` | datos de antecedentes laborales | RF07 |
| `Notificacion` | id, mensaje, fecha, leida, destinatarioId | RF08 |
| `Capacitacion` | id, nombreCurso, horas, estadoValidacion | RF10 |

Estados de un documento: `Pendiente` → `Aprobado` o `Rechazado`.

### Tabla Room `documentos`

| Columna | Tipo | Nota |
|---|---|---|
| id | INTEGER, PK autogenerada | La asigna Room |
| tipo, comentario, fecha, estado | TEXT | |
| foto | BLOB, nulo | Imagen JPEG comprimida al 80 % |
| propietarioId | INTEGER | Quién subió el documento |
| propietarioNombre | TEXT | Para mostrarlo sin consultar usuarios |

`DocumentoEntity` (persistencia) y `Documento` (dominio) son clases distintas a propósito: la UI no depende de detalles de almacenamiento y la foto pesada no viaja por todas las pantallas (solo el indicador `tieneFoto`). El repositorio hace la conversión.

## 4. Flujos principales

### 4.1 Subir un documento con foto (RF02)

1. `SubirDocumentoScreen`: el usuario elige tipo, escribe un comentario y pulsa **Tomar foto**.
2. El launcher `TakePicturePreview` abre la app de Cámara y devuelve un `Bitmap`; la pantalla lo entrega a `viewModel.onFotoCapturada(...)`, que lo guarda en `uiState` para la vista previa.
3. Al pulsar **Enviar documento**, `guardarDocumento(usuario, onExito)`:
   - sale sin hacer nada si el rol no es Funcionario;
   - valida con `validarCamposDocumento` (tipo obligatorio, comentario ≤ 200 caracteres) y publica los errores en `uiState`;
   - si es válido, comprime el `Bitmap` a JPEG (`ByteArray`) y, en `viewModelScope.launch`, llama a `repository.guardar(...)`.
4. `DocumentosRepository.guardar` crea la entidad con estado `Pendiente`, la inserta con `dao.insertar` y devuelve el `Documento` ya con su id.
5. Room emite la lista nueva por el `Flow`; `MisDocumentosScreen` y `ValidarDocumentosScreen` se actualizan solas.
6. `onExito` avisa al `NavHost`, que registra "Subió documento" en auditoría y navega a "Mis documentos".

### 4.2 Validar un documento (RF03 → RF06 → RF08)

1. `ValidarDocumentosScreen` muestra solo los `Pendiente` (`viewModel.pendientes(...)`).
2. **Aprobar** o **Rechazar** llama a `validarDocumento(id, nuevoEstado, onRegistrado)`.
3. El repositorio hace `UPDATE ... SET estado` y devuelve el documento ya actualizado (no depende de que el `Flow` haya reemitido).
4. El `NavHost` recibe el documento y hace dos cosas: registra la acción en `AuditoriaViewModel` (que la guarda en Room, tabla `auditoria`) y envía una notificación a `documento.propietarioId`. Al subir un documento, además se avisa a los Administrativos (tabla `notificaciones` en Room).

### 4.3 Inicio y cierre de sesión, y permisos (RF01)

1. `LoginViewModel.iniciarSesion` valida formato de correo y contraseña de 4+ caracteres, y busca el correo en `directorio()`.
2. Un correo desconocido muestra "Usuario no registrado" y no entra.
3. `directorio` apunta a la lista de `UsuariosViewModel`, así que un cambio de rol del Administrador se aplica en el siguiente login.
4. `MenuPrincipalScreen` muestra los accesos del rol (`accesosParaRol`) y un botón **Cerrar sesión**.
   Al pulsarlo, el NavHost registra "Cerró sesión" en auditoría, llama a `loginViewModel.cerrarSesion()` y `documentosViewModel.limpiarFormulario()`, y navega al login vaciando toda la pila (`popUpTo(graph.id)`), de modo que "Atrás" no vuelve a pantallas del usuario anterior.
5. `CmqSaludNavHost.tienePermiso(ruta)` consulta `rutasPermitidasParaRol(rol)`, que sale de la **misma tabla** que el menú. Si no hay permiso, la ruta muestra "No tienes permiso para acceder a esta sección".

## 5. Control de acceso

| Capa de protección | Dónde | Qué evita |
|---|---|---|
| Menú por rol | `accesosParaRol` | Que el usuario vea opciones que no le corresponden |
| Guardia de rutas | `tienePermiso` en el NavHost | Que se abra una pantalla ajena aunque se conozca su ruta |
| Visibilidad de datos | `documentosVisiblesPara` | Que un funcionario vea documentos de otros |
| Regla en el ViewModel | `guardarDocumento` | Que un rol no autorizado suba documentos |
| Reglas de administración | `UsuariosViewModel.cambiarRol` | Cambiar el propio rol o asignar un rol inexistente |

Matriz de permisos: ver el README.

## 6. Decisiones de diseño y su justificación

| Decisión | Motivo |
|---|---|
| Entidad Room separada del modelo de dominio | Aísla la UI de la base de datos y evita cargar la foto en cada lista |
| Repository entre ViewModel y DAO | El ViewModel no escribe SQL; se puede probar con un DAO falso |
| `AndroidViewModel` en `DocumentosViewModel` | Necesita `Application` para abrir Room; `viewModel()` lo crea sin factory propia |
| `TakePicturePreview` en vez de CameraX | Sin permisos ni archivos temporales; suficiente para el MVP |
| Foto como BLOB JPEG | Persiste con el documento sin gestionar archivos |
| `fallbackToDestructiveMigration` | Datos ficticios: se prefiere recrear la base a escribir migraciones |
| Validación como función pura | Se prueba sin Android ni ViewModel |
| Tabla única de accesos por rol | Menú y guardia de rutas no pueden desincronizarse |
| Solo `Documento` en Room | Alcance del MVP; el patrón es replicable al resto |

## 7. Pruebas

Pruebas unitarias locales (JUnit 4), 71 en total, con el patrón *arrange / act / assert*.

| Clase | Qué verifica |
|---|---|
| `LoginViewModelTest` | Errores de correo/contraseña, usuario desconocido, login válido, cierre de sesión |
| `DocumentoValidacionTest` | Tipo vacío y comentario > 200 caracteres |
| `DocumentosRepositoryTest` | Guardar como Pendiente, con foto, actualizar estado, listar (DAO falso) |
| `PermisosTest` | Qué documentos ve cada rol |
| `UsuariosViewModelTest` | Cambio de rol, propio rol, rol inválido, login con directorio actualizado |
| `SolicitudesViewModelTest` | Aprobar y rechazar solicitudes |
| `AuditoriaRepositoryTest` | Registro, orden, ids correlativos y fecha (DAO falso) |
| `NotificacionesRepositoryTest` | Notificar, marcar leída y orden (DAO falso) |
| `NotificacionesReglasTest` | Filtro por usuario, contador de no leídas y a quién avisar |
| `CapacitacionesViewModelTest` | Validación de nombre y horas, registro |
| `AntecedentesViewModelTest` | Búsqueda de funcionarios |

Un **DAO falso** (`FakeDocumentoDao`) implementa la misma interfaz que Room pero guarda en una lista en memoria. Así se prueba la lógica del repositorio sin SQLite ni emulador. `runTest` ejecuta funciones `suspend` dentro de la prueba.

**No cubierto:** las pantallas Compose (requieren pruebas instrumentadas), la cámara real y Room real.

## 8. Cómo extender

**Persistir otra entidad (por ejemplo, `Solicitud`):**

1. Crear `SolicitudEntity` (`@Entity`) y `SolicitudDao` (`@Dao`) en `data/local/`.
2. Agregar la entidad a `@Database(entities = [...])` y subir `version`.
3. Crear `SolicitudesRepository` en `data/repository/` con el mapeo entidad ↔ dominio.
4. Convertir el ViewModel en `AndroidViewModel`, exponer un `StateFlow` y llamar al repositorio desde `viewModelScope.launch`.
5. En la pantalla, usar `collectAsStateWithLifecycle()`.
6. Escribir una prueba del repositorio con un DAO falso.

**Agregar un rol o una pantalla:**

1. Agregar el rol a `rolesDisponibles` (`UsuariosViewModel`).
2. Agregar su lista de accesos en `accesosParaRol` (`MenuPrincipalScreen`).
3. Registrar la ruta con `composable(...)` en el NavHost, con su `if (!tienePermiso(...))`.

## 9. Mejoras futuras

- Persistir el resto de las entidades y migrar a Room con migraciones reales.
- Contraseñas con hash y sesión real (hoy el cierre de sesión solo limpia el estado en memoria).
- Mostrar la foto en las listas y permitir elegir un archivo existente (RF02 menciona cámara *o* archivo).
- Pruebas de interfaz con `compose-ui-test`.
- Inyección de dependencias (Hilt) para reemplazar la creación manual del repositorio.
