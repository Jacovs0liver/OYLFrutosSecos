package cl.oyl.catalogo;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
class Acceso {
    private final String clave;
    Acceso(@Value("${oyl.admin:123}") String clave) { this.clave = clave; }

    boolean esAdmin(String sesion) { return ("Admin " + clave).equals(sesion); }

    void administrador(String sesion) {
        if (!esAdmin(sesion)) throw new ResponseStatusException(FORBIDDEN, "Acceso de administrador requerido");
    }

    String cliente(String sesion) {
        if (sesion != null && sesion.startsWith("Bearer ")) {
            try { return UUID.fromString(sesion.substring(7)).toString(); }
            catch (IllegalArgumentException ignored) { }
        }
        throw new ResponseStatusException(UNAUTHORIZED, "Sesión de cliente requerida");
    }
    String destinatario(String sesion) { return esAdmin(sesion) ? "admin" : cliente(sesion); }
}
