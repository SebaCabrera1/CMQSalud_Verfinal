package cl.cmqsalud.app.model

/**
 * RF01 — Modelo de datos para el usuario autenticado.
 * Corresponde a la entidad USUARIO del modelo relacional preliminar.
 * El rol determina qué puede ver y hacer dentro de la app (control de acceso):
 * el menú principal y la guardia de rutas del NavHost se basan en este campo.
 */
data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String, // se usa como identificador al iniciar sesión
    val rol: String // "Funcionario", "Administrativo", "Jefatura", "RRHH", "Administrador", "TI"
)
