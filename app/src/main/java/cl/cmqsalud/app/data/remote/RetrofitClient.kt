package cl.cmqsalud.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * API simulada: el JSON vive en el repositorio de GitHub (carpeta api/) y se sirve
 * como archivo estático por la URL "raw". No hay servidor propio; solo datos ficticios.
 */
object RetrofitClient {
    private const val BASE_URL =
        "https://raw.githubusercontent.com/SebaCabrera1/CMQSalud_Verfinal/main/"

    val solicitudesApi: SolicitudesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> data class
            .build()
            .create(SolicitudesApiService::class.java)
    }
}
