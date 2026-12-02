package cl.oyl.catalogo;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Configuration
class Comunicacion {
    @Bean @LoadBalanced RestClient.Builder servicios() { return RestClient.builder(); }
}

@Component
class ClientesRemotos {
    private final RestClient usuarios;
    ClientesRemotos(RestClient.Builder builder) { usuarios = builder.baseUrl("http://usuarios").build(); }

    void verificar(String sesion) {
        try {
            usuarios.get().uri("/api/usuarios/me").header("Authorization", sesion)
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(CONFLICT, "Actualiza tu perfil antes de comprar");
        } catch (RestClientException | IllegalStateException e) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Usuarios sin conexión");
        }
    }
}
