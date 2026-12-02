package cl.oyl.retiros;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Configuration
class Clientes {
    @Bean @LoadBalanced RestClient.Builder servicios() { return RestClient.builder(); }
}

@RestController
@RequestMapping(value="/api/catalogo", produces="application/json")
class CatalogoController {
    private final RestClient productos;
    CatalogoController(RestClient.Builder servicios) {
        productos = servicios.baseUrl("http://productos").build();
    }

    @GetMapping String catalogo() { return consultar("/api/productos"); }
    @GetMapping("/{id}") String ficha(@PathVariable long id) { return consultar("/api/productos/" + id); }

    private String consultar(String ruta) {
        try { return productos.get().uri(ruta).retrieve().body(String.class); }
        catch (RestClientResponseException e) { throw new ResponseStatusException(e.getStatusCode()); }
        catch (RestClientException | IllegalStateException e) { throw new ResponseStatusException(SERVICE_UNAVAILABLE,"Productos sin conexión"); }
    }
}
