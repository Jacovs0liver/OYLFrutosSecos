package cl.oyl.frutossecos.ui.components

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import cl.oyl.frutossecos.ui.ConsultaUiState

@Composable
fun EstadoConsulta(estado: ConsultaUiState<*>, reintentar: () -> Unit) {
    when {
        estado.cargando -> Text("Consultando servicio…")
        estado.error != null -> {
            Text(estado.error)
            TextButton(onClick = reintentar) { Text("Reintentar") }
        }
        estado.datos != null -> Text("Fuente: servicio OYL")
    }
}
