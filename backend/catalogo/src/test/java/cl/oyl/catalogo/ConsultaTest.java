package cl.oyl.catalogo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:catalogo")
class ConsultaTest {
    @Autowired TestRestTemplate http;

    @Test
    void listaContieneLaSemilla() {
        var lista = http.getForObject("/api/productos", FichaProducto[].class);
        assertThat(lista).hasSize(9);
        assertThat(lista[0].nombre()).isEqualTo("Almendras naturales");
    }

    @Test
    void buscaPorId() {
        var dato = http.getForObject("/api/productos/1", FichaProducto.class);
        assertThat(dato.id()).isEqualTo(1);
    }

    @Test
    void idDesconocidoDevuelve404() {
        assertThat(http.getForEntity("/api/productos/999999", String.class)
                .getStatusCode().value()).isEqualTo(404);
    }
}
