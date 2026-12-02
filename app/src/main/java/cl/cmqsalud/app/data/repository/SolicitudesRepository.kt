package cl.cmqsalud.app.data.repository

import cl.cmqsalud.app.data.remote.RetrofitClient
import cl.cmqsalud.app.data.remote.SolicitudesApiService
import cl.cmqsalud.app.data.remote.toModelo
import cl.cmqsalud.app.model.Solicitud

/** Fuente de solicitudes. Interfaz para poder reemplazarla por un falso en las pruebas. */
interface SolicitudesRepository {
    /** Lanza excepción si la red o la API fallan; el ViewModel la convierte en estado Error. */
    suspend fun obtenerSolicitudes(): List<Solicitud>
}

class SolicitudesRepositoryImpl(
    private val api: SolicitudesApiService = RetrofitClient.solicitudesApi
) : SolicitudesRepository {
    override suspend fun obtenerSolicitudes(): List<Solicitud> =
        api.getSolicitudes().map { it.toModelo() }
}
