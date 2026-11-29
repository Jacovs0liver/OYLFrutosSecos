package cl.oyl.frutossecos

import cl.oyl.frutossecos.data.ConsultaRepository
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Test

class ServiciosLocalesTest {
    @Test
    fun retrofitLeeAmbosServiciosSpringBoot() {
        assumeTrue(System.getenv("OYL_PROBAR_SERVICIOS") == "1")
        val repo = ConsultaRepository()
        runBlocking {
            repo.getProducto(1).nombre shouldBe "Almendras naturales"
            repo.getPuntos().first().nombre shouldBe "Tienda Santiago Centro"
        }
    }
}
