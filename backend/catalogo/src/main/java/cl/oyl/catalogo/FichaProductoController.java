package cl.oyl.catalogo;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/productos")
public class FichaProductoController {
    private final JdbcClient jdbc;

    public FichaProductoController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<FichaProducto> listar() {
        return jdbc.sql("SELECT * FROM productos ORDER BY id").query(FichaProducto.class).list();
    }

    @GetMapping("/{id}")
    public FichaProducto buscar(@PathVariable long id) {
        return jdbc.sql("SELECT * FROM productos WHERE id = :id").param("id", id)
                .query(FichaProducto.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
