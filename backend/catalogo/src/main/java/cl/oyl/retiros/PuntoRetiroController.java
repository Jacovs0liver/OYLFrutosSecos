package cl.oyl.retiros;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/puntos")
public class PuntoRetiroController {
    private final JdbcClient jdbc;

    public PuntoRetiroController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<PuntoRetiro> listar() {
        return jdbc.sql("SELECT * FROM puntos ORDER BY id").query(PuntoRetiro.class).list();
    }

    @GetMapping("/{id}")
    public PuntoRetiro buscar(@PathVariable long id) {
        return jdbc.sql("SELECT * FROM puntos WHERE id = :id").param("id", id)
                .query(PuntoRetiro.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
