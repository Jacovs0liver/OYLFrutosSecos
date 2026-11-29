package cl.oyl.frutossecos

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.oyl.frutossecos.data.ConsultaRepository
import cl.oyl.frutossecos.data.PuntoRetiro
import cl.oyl.frutossecos.data.model.FichaProducto
import cl.oyl.frutossecos.data.remote.CatalogoApi
import cl.oyl.frutossecos.data.remote.RetirosApi
import cl.oyl.frutossecos.ui.ConsultaViewModel
import cl.oyl.frutossecos.ui.components.EstadoConsulta
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test

class EstadoConsultaTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun muestraCargaErrorYResultadoAlReintentar() {
        val primera = CompletableDeferred<List<PuntoRetiro>>()
        val api = object : RetirosApi {
            var intentos = 0
            override suspend fun getPuntos(): List<PuntoRetiro> {
                intentos++
                return if (intentos == 1) primera.await() else emptyList()
            }
        }
        val catalogo = object : CatalogoApi {
            override suspend fun getProducto(id: Long): FichaProducto = error("Fuera de esta prueba")
        }
        val vm = ConsultaViewModel(ConsultaRepository(catalogo, api))
        compose.setContent {
            val estado by vm.estadoPuntos.collectAsState()
            EstadoConsulta(estado, vm::cargarPuntos)
        }
        compose.runOnIdle { vm.cargarPuntos() }
        compose.onNodeWithText("Consultando servicio…").assertIsDisplayed()
        compose.runOnIdle { primera.completeExceptionally(IOException()) }
        compose.onNodeWithText("Reintentar").performClick()
        compose.onNodeWithText("Fuente: servicio OYL").assertIsDisplayed()
    }
}
