package cl.oyl.frutossecos.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class Feriado(val date: String, val localName: String)
interface CalendarioApi {
    @GET("api/v3/PublicHolidays/{anio}/CL")
    suspend fun feriados(@Path("anio") anio: Int): List<Feriado>
}
private val calendario by lazy {
    Retrofit.Builder().baseUrl("https://date.nager.at/").addConverterFactory(GsonConverterFactory.create())
        .build().create(CalendarioApi::class.java)
}
@Composable
fun FeriadosRetiro() {
    var mensaje by remember { mutableStateOf("Consultando feriados de Chile…") }
    LaunchedEffect(Unit) {
        mensaje = try {
            val hoy = LocalDate.now(java.time.ZoneId.of("America/Santiago"))
            val proximo = calendario.feriados(hoy.year).firstOrNull { it.date >= hoy.toString() }
                ?: calendario.feriados(hoy.year + 1).firstOrNull()
            proximo?.let { "Próximo feriado · ${it.date} · ${it.localName} (Nager.Date)" }
                ?: "Sin feriados próximos publicados."
        } catch (e: CancellationException) { throw e }
          catch (e: Exception) { "Calendario de feriados sin conexión." }
    }
    Text(mensaje)
}
