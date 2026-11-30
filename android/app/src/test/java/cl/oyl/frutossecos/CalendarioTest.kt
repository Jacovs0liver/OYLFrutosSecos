package cl.oyl.frutossecos

import cl.oyl.frutossecos.data.remote.*
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class CalendarioTest {
    @Test fun incluyeElDiaActualYBuscaEnEneroAlTerminarElAnio() = runBlocking {
        val api = object : CalendarioApi {
            override suspend fun feriados(anio: Int) = listOf(Feriado("$anio-01-01","Año Nuevo"))
        }
        assertEquals("2026-01-01", siguienteFeriado(LocalDate.of(2026,1,1),api)?.date)
        assertEquals("2027-01-01", siguienteFeriado(LocalDate.of(2026,12,31),api)?.date)
    }

    @Test fun consultaRealDeChileConRetrofit() = runBlocking {
        assumeTrue(System.getenv("OYL_PROBAR_CALENDARIO") == "1")
        val feriado = siguienteFeriado(LocalDate.of(2026,1,1))
        assertEquals("2026-01-01", feriado?.date)
        assertFalse(feriado?.localName.isNullOrBlank())
    }
}
