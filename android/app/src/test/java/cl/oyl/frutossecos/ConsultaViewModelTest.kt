package cl.oyl.frutossecos

import cl.oyl.frutossecos.data.ConsultaRepository
import cl.oyl.frutossecos.data.PuntoRetiro
import cl.oyl.frutossecos.data.model.FichaProducto
import cl.oyl.frutossecos.ui.ConsultaViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConsultaViewModelTest {
    private val repo = mockk<ConsultaRepository>()
    @Before fun preparar() { Dispatchers.setMain(StandardTestDispatcher()) }
    @After fun limpiar() { Dispatchers.resetMain() }

    @Test
    fun recuperaLosPuntosTrasUnError() = runTest {
        val vm = ConsultaViewModel(repo)
        coEvery { repo.getPuntos() } throws IOException()
        vm.cargarPuntos()
        vm.estadoPuntos.value.cargando shouldBe true
        advanceUntilIdle()
        vm.estadoPuntos.value.error shouldBe "Servicio sin conexión. Se muestran los datos locales."
        val puntos = listOf(PuntoRetiro(1, "Tienda", "Centro", "10 a 18", -33.4, -70.6))
        coEvery { repo.getPuntos() } returns puntos
        vm.cargarPuntos()
        advanceUntilIdle()
        vm.estadoPuntos.value.datos shouldBe puntos
        vm.estadoPuntos.value.error shouldBe null
    }

    @Test
    fun noAsociaUnaFichaCentralAOtroProductoLocal() = runTest {
        coEvery { repo.getProducto(1) } returns FichaProducto(1, "Almendras", "", "", "")
        val vm = ConsultaViewModel(repo)
        vm.cargarFicha(1, "Producto propio")
        advanceUntilIdle()
        vm.estadoFicha.value.datos shouldBe null
        vm.estadoFicha.value.error shouldBe "Sin registro en el catálogo central."
    }
}
