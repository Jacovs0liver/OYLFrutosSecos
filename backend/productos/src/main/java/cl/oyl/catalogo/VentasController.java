package cl.oyl.catalogo;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class VentasController {
    record Ajuste(int cantidad,String motivo) {}
    record Cambio(String estado) {}
    record Token(String token) {}
    private final JdbcClient db;
    private final Comercio comercio;
    private final Acceso acceso;
    private final ClientesRemotos clientes;
    VentasController(JdbcClient db, Comercio comercio, Acceso acceso, ClientesRemotos clientes) {
        this.clientes=clientes;
        this.db=db; this.comercio=comercio; this.acceso=acceso;
    }
    @PostMapping("/productos") @ResponseStatus(HttpStatus.CREATED)
    long crear(@RequestHeader("Authorization") String sesion,@RequestBody FichaProducto p) {
        acceso.administrador(sesion);
        Comercio.validarProducto(p);
        long id=db.sql("SELECT NEXT VALUE FOR producto_seq").query(Long.class).single();
        db.sql("INSERT INTO productos (id,nombre,categoria,descripcion,presentacion,precio,stock,activo) VALUES (?,?,?,?,?,?,?,?)")
                .params(id,p.nombre(),p.categoria(),p.descripcion(),p.presentacion(),p.precio(),p.stock(),p.activo()).update();
        return id;
    }
    @PutMapping("/productos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void editar(@RequestHeader("Authorization") String sesion,@PathVariable long id,@RequestBody FichaProducto p) {
        acceso.administrador(sesion);
        Comercio.validarProducto(p);
        existe(db.sql("UPDATE productos SET nombre=?,categoria=?,descripcion=?,presentacion=?,precio=?,activo=? WHERE id=?")
                .params(p.nombre(),p.categoria(),p.descripcion(),p.presentacion(),p.precio(),p.activo(),id).update());
    }
    @DeleteMapping("/productos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void retirar(@RequestHeader("Authorization") String sesion,@PathVariable long id) {
        acceso.administrador(sesion);
        existe(db.sql("UPDATE productos SET activo=FALSE WHERE id=?").param(id).update());
    }
    private void existe(int filas) {
        if(filas==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Producto desconocido");
    }
    @PostMapping("/productos/{id}/movimientos") @ResponseStatus(HttpStatus.NO_CONTENT)
    void mover(@RequestHeader("Authorization") String sesion,@PathVariable long id,@RequestBody Ajuste ajuste) {
        acceso.administrador(sesion);
        comercio.mover(id,ajuste.cantidad(),ajuste.motivo());
    }
    @GetMapping("/movimientos")
    List<Comercio.Movimiento> movimientos(@RequestHeader("Authorization") String sesion) {
        acceso.administrador(sesion);
        return db.sql("SELECT * FROM movimientos ORDER BY id DESC LIMIT 50").query(Comercio.Movimiento.class).list();
    }
    @PostMapping("/pedidos") @ResponseStatus(HttpStatus.CREATED)
    long comprar(@RequestHeader("Authorization") String sesion,@RequestBody Comercio.Compra compra) {
        var cliente = acceso.cliente(sesion);
        clientes.verificar(sesion);
        return comercio.comprar(cliente, compra);
    }
    @GetMapping("/pedidos")
    List<Comercio.Vista> pedidos(@RequestHeader("Authorization") String sesion) {
        return comercio.pedidos(acceso.destinatario(sesion));
    }
    @PutMapping("/pedidos/{id}/estado") @ResponseStatus(HttpStatus.NO_CONTENT)
    void avanzar(@RequestHeader("Authorization") String sesion,@PathVariable long id,@RequestBody Cambio cambio) {
        acceso.administrador(sesion);
        comercio.avanzar(id,cambio.estado());
    }
    @PutMapping("/dispositivos") @ResponseStatus(HttpStatus.NO_CONTENT)
    void registrar(@RequestHeader("Authorization") String sesion,@RequestBody Token token) {
        String destino=acceso.destinatario(sesion);
        Comercio.validar(Comercio.largo(token.token(),10,512),"Token inválido");
        db.sql("MERGE INTO dispositivos (token,destinatario) KEY(token) VALUES (?,?)").params(token.token(),destino).update();
    }
}
