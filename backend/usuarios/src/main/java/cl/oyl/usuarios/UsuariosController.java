package cl.oyl.usuarios;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/usuarios/me")
class UsuariosController {
    record Perfil(String nombre) {}
    private final JdbcClient db;
    UsuariosController(JdbcClient db) { this.db = db; }

    private UUID cliente(String sesion) {
        if (sesion.startsWith("Bearer ")) {
            try { return UUID.fromString(sesion.substring(7)); }
            catch (IllegalArgumentException e) { throw new ResponseStatusException(UNAUTHORIZED); }
        }
        throw new ResponseStatusException(UNAUTHORIZED);
    }

    @PutMapping @ResponseStatus(NO_CONTENT)
    void guardar(@RequestHeader("Authorization") String sesion, @RequestBody Perfil perfil) {
        var id = cliente(sesion);
        if (perfil.nombre() == null || perfil.nombre().isBlank() || perfil.nombre().length() > 160)
            throw new ResponseStatusException(BAD_REQUEST);
        db.sql("MERGE INTO clientes(id,nombre) KEY(id) VALUES (?,?)").params(id,perfil.nombre().trim()).update();
    }

    @GetMapping
    Perfil perfil(@RequestHeader("Authorization") String sesion) {
        return db.sql("SELECT nombre FROM clientes WHERE id=?").param(cliente(sesion))
                .query(Perfil.class).optional().orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
