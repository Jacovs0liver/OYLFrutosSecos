package cl.oyl.frutossecos.data.remote

import java.time.LocalDate
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class Feriado(val date: String, val localName: String)
interface CalendarioApi {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<Feriado>
}
internal val calendario by lazy {
    Retrofit.Builder().baseUrl("https://date.nager.at/").addConverterFactory(GsonConverterFactory.create())
        .build().create(CalendarioApi::class.java)
}

suspend fun siguienteFeriado(hoy: LocalDate, api: CalendarioApi = calendario): Feriado? =
    api.feriados(hoy.year).firstOrNull { it.date >= hoy.toString() }
        ?: api.feriados(hoy.year + 1).firstOrNull()
