package cl.oyl.retiros;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:retiros")
class ConsultaTest {
    @Autowired TestRestTemplate http;

    @Test
    void listaContieneLaSemilla() {
        var lista = http.getForObject("/api/puntos", PuntoRetiro[].class);
        assertThat(lista).hasSize(2);
        assertThat(lista[0].nombre()).isEqualTo("Tienda Santiago Centro");
    }

    @Test
    void buscaPorId() {
        var dato = http.getForObject("/api/puntos/1", PuntoRetiro.class);
        assertThat(dato.id()).isEqualTo(1);
    }

    @Test
    void idDesconocidoDevuelve404() {
        assertThat(http.getForEntity("/api/puntos/999999", String.class)
                .getStatusCode().value()).isEqualTo(404);
    }
}
