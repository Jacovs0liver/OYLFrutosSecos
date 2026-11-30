package cl.oyl.frutossecos.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import cl.oyl.frutossecos.data.remote.siguienteFeriado

@Composable
fun FeriadosRetiro(consultar: suspend (LocalDate) -> cl.oyl.frutossecos.data.remote.Feriado? = { siguienteFeriado(it) }) {
    var mensaje by remember { mutableStateOf("Consultando feriados de Chile…") }
    LaunchedEffect(Unit) {
        mensaje = try {
            val hoy = LocalDate.now(java.time.ZoneId.of("America/Santiago"))
            val proximo = consultar(hoy)
            proximo?.let { "Próximo feriado · ${it.date} · ${it.localName} (Nager.Date)" }
                ?: "Sin feriados próximos publicados."
        } catch (e: CancellationException) { throw e }
          catch (e: Exception) { "Calendario de feriados sin conexión." }
    }
    Text(mensaje)
}
