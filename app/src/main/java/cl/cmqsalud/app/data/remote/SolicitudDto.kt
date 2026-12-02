package cl.cmqsalud.app.data.remote

import cl.cmqsalud.app.model.Solicitud
import cl.cmqsalud.app.model.normalizarEstado

/**
 * DTO = forma EXACTA del JSON que entrega la API. Gson rellena estos campos por nombre.
 * Son nulables porque una API real puede omitir campos; el mapper decide qué hacer con eso.
 */
data class SolicitudDto(
    val id: Int?,
    val funcionario: String?,
    val tipo: String?,
    val fecha: String?,
    val estado: String?
)

/** Convierte el DTO (formato de la API) al modelo de la app. */
fun SolicitudDto.toModelo(): Solicitud = Solicitud(
    id = id ?: 0,
    nombreFuncionario = funcionario ?: "Sin nombre",
    tipo = tipo ?: "Sin tipo",
    fecha = fecha ?: "",
    estado = normalizarEstado(estado)
)
