package cl.cmqsalud.app.data.remote

import retrofit2.http.GET

/**
 * Contrato de la API: Retrofit genera la implementación a partir de estas anotaciones.
 * GET <baseUrl>/api/solicitudes.json  ->  lista de SolicitudDto
 * `suspend`: se ejecuta en una corrutina sin bloquear la interfaz.
 */
interface SolicitudesApiService {
    @GET("api/solicitudes.json")
    suspend fun getSolicitudes(): List<SolicitudDto>
}
