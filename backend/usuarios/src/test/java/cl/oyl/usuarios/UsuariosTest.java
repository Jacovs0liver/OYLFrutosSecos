package cl.oyl.usuarios;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:usuarios","eureka.client.enabled=false"})
class UsuariosTest {
    @Autowired UsuariosController usuarios;
    @Test void cadaClienteActualizaSoloSuPerfil() {
        String a="Bearer "+UUID.randomUUID(), b="Bearer "+UUID.randomUUID();
        usuarios.guardar(a,new UsuariosController.Perfil("Ana"));
        usuarios.guardar(a,new UsuariosController.Perfil("Ana Pérez"));
        assertThat(usuarios.perfil(a).nombre()).isEqualTo("Ana Pérez");
        assertThatThrownBy(()->usuarios.perfil(b)).isInstanceOf(ResponseStatusException.class);
    }
}
