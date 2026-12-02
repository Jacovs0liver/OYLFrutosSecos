package cl.oyl.catalogo;

import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/avisos")
class AvisosController {
    record Aviso(long id, String titulo, String mensaje, String destino) {}
    private final JdbcClient db;
    private final Acceso acceso;
    private final Object cambios = new Object();
    AvisosController(JdbcClient db, Acceso acceso) { this.db=db; this.acceso=acceso; }

    @EventListener
    public void guardar(Comercio.Aviso a) {
        db.sql("INSERT INTO avisos(receptor,titulo,mensaje,destino) VALUES (?,?,?,?)")
                .params(a.destinatario(),a.titulo(),a.mensaje(),a.destino()).update();
    }

    @TransactionalEventListener
    public void despertar(Comercio.Aviso aviso) {
        synchronized (cambios) { cambios.notifyAll(); }
    }

    @GetMapping
    public List<Aviso> recibir(@RequestHeader("Authorization") String sesion,
            @RequestParam(defaultValue="0") long desde, @RequestParam(defaultValue="false") boolean esperar)
            throws InterruptedException {
        String receptor=acceso.destinatario(sesion);
        synchronized(cambios) {
            var filas=nuevos(receptor,desde);
            if (!filas.isEmpty() || !esperar) return filas;
            cambios.wait(5000);
            return nuevos(receptor,desde);
        }
    }
    private List<Aviso> nuevos(String receptor,long desde) {
        return db.sql("SELECT id,titulo,mensaje,destino FROM avisos WHERE receptor=? AND id>? ORDER BY id LIMIT 100")
                .params(receptor,desde).query(Aviso.class).list();
    }
}
