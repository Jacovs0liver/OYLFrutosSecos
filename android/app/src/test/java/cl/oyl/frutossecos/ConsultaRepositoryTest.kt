package cl.oyl.frutossecos

import cl.oyl.frutossecos.data.ConsultaRepository
import cl.oyl.frutossecos.data.model.FichaProducto
import cl.oyl.frutossecos.data.remote.CatalogoApi
import cl.oyl.frutossecos.data.remote.RetirosApi
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ConsultaRepositoryTest {
    private val catalogo = mockk<CatalogoApi>()
    private val retiros = mockk<RetirosApi>()
    private val repo = ConsultaRepository(catalogo, retiros)

    @Test
    fun consultaElIdSolicitado() = runTest {
        val ficha = FichaProducto(2, "Nueces", "Frutos secos", "Sin sal", "250 g")
        coEvery { catalogo.getProducto(2) } returns ficha
        repo.getProducto(2) shouldBe ficha
        coVerify(exactly = 1) { catalogo.getProducto(2) }
    }

    @Test
    fun propagaElErrorDeConexion() = runTest {
        coEvery { retiros.getPuntos() } throws IOException("Sin red")
        shouldThrow<IOException> { repo.getPuntos() }
        Unit
    }
}
