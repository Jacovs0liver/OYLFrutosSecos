package cl.oyl.catalogo;

import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
class Comercio {
    record Item(long productoId, int cantidad, int precio) {}
    record Compra(UUID solicitud, String modalidad, String contacto, List<Item> items) {}
    record Linea(long productoId, String nombre, int precio, int cantidad) {}
    record Cabecera(long id, String cliente, long fecha, long total, String estado, String modalidad, String contacto) {}
    record Vista(Cabecera pedido, List<Linea> lineas) {}
    record Movimiento(long id, long productoId, long fecha, int cantidad, String motivo) {}
    record Aviso(String destinatario, String titulo, String mensaje, String destino) {}
    private final JdbcClient db;
    private final ApplicationEventPublisher eventos;
    Comercio(JdbcClient db, ApplicationEventPublisher eventos) { this.db=db; this.eventos=eventos; }

    static void validar(boolean condicion, String detalle) {
        if (!condicion) throw new ResponseStatusException(BAD_REQUEST, detalle);
    }
    static boolean largo(String valor, int min, int max) {
        return valor != null && valor.trim().length() >= min && valor.trim().length() <= max;
    }
    static void validarProducto(FichaProducto p) {
        validar(largo(p.nombre(),2,80) && largo(p.descripcion(),10,500) && largo(p.presentacion(),2,60), "Revisa los datos del producto");
        validar(p.categoria()!=null && List.of("Frutos secos","Semillas","Deshidratados").contains(p.categoria()), "Categoría desconocida");
        validar(p.precio()>0 && p.precio()<=10000000 && p.stock()>=0 && p.stock()<=100000, "Precio o stock inválido");
    }

    @Transactional
    public long comprar(String cliente, Compra compra) {
        validar(compra.solicitud()!=null && largo(compra.contacto(),5,180) && compra.modalidad()!=null
                && List.of("Retiro en tienda","Despacho a domicilio").contains(compra.modalidad()), "Revisa la confirmación");
        validar(compra.items()!=null && !compra.items().isEmpty(), "Carrito vacío");
        // Una caja pequeña comparte el mismo inventario. La petición repetida recibe el mismo pedido.
        db.sql("SELECT id FROM control_venta WHERE id=1 FOR UPDATE").query(Integer.class).single();
        var previo=db.sql("SELECT id FROM pedidos WHERE cliente=? AND solicitud=?").params(cliente,compra.solicitud()).query(Long.class).optional();
        if (previo.isPresent()) return previo.get();
        Set<Long> vistos=new HashSet<>();
        List<Linea> lineas=new ArrayList<>();
        long total=0;
        for (Item i:compra.items()) {
            validar(i!=null && i.cantidad()>0 && i.cantidad()<=999 && vistos.add(i.productoId()), "Línea inválida");
            var p=db.sql("SELECT * FROM productos WHERE id=? FOR UPDATE").param(i.productoId()).query(FichaProducto.class).optional()
                    .orElseThrow(()->new ResponseStatusException(NOT_FOUND,"Producto inexistente"));
            if (!p.activo() || p.stock()<i.cantidad() || p.precio()!=i.precio())
                throw new ResponseStatusException(CONFLICT,"Cambió el precio o stock de "+p.nombre());
            db.sql("UPDATE productos SET stock=stock-? WHERE id=?").params(i.cantidad(),p.id()).update();
            total+=(long)p.precio()*i.cantidad();
            lineas.add(new Linea(p.id(),p.nombre(),p.precio(),i.cantidad()));
            if (p.stock()-i.cantidad()<=5) eventos.publishEvent(new Aviso("admin","Stock bajo",p.nombre(),"Inventario"));
        }
        long fecha=System.currentTimeMillis();
        db.sql("INSERT INTO pedidos(cliente,solicitud,fecha,estado,modalidad,contacto,total) VALUES (?,?,?,'Pendiente de Validación',?,?,?)")
                .params(cliente,compra.solicitud(),fecha,compra.modalidad(),compra.contacto().trim(),total).update();
        long id=db.sql("SELECT id FROM pedidos WHERE cliente=? AND solicitud=?").params(cliente,compra.solicitud()).query(Long.class).single();
        for (var l:lineas) {
            db.sql("INSERT INTO lineas VALUES (?,?,?,?,?)").params(id,l.productoId(),l.nombre(),l.precio(),l.cantidad()).update();
            registrarMovimiento(l.productoId(),-l.cantidad(),"Pedido #"+id);
        }
        eventos.publishEvent(new Aviso("admin","Nuevo pedido","Pedido #"+id,"Pedidos"));
        eventos.publishEvent(new Aviso(cliente,"Pedido recibido","Pedido #"+id,"Pedidos"));
        return id;
    }

    List<Vista> pedidos(String destinatario) {
        var consulta=db.sql("SELECT * FROM pedidos WHERE ?='admin' OR cliente=? ORDER BY id DESC").params(destinatario,destinatario);
        return consulta.query(Cabecera.class).list().stream().map(p->new Vista(
                new Cabecera(p.id(),null,p.fecha(),p.total(),p.estado(),p.modalidad(),p.contacto()),
                db.sql("SELECT producto_id,nombre,precio,cantidad FROM lineas WHERE pedido_id=? ORDER BY producto_id").param(p.id()).query(Linea.class).list())).toList();
    }

    @Transactional
    public void avanzar(long id, String esperado) {
        var estados=List.of("Pendiente de Validación","Confirmado","Preparado","Entregado");
        validar(esperado!=null && estados.contains(esperado) && !esperado.equals("Entregado"),"Estado inválido");
        String siguiente=estados.get(estados.indexOf(esperado)+1);
        if (db.sql("UPDATE pedidos SET estado=? WHERE id=? AND estado=?").params(siguiente,id,esperado).update()!=1)
            throw new ResponseStatusException(CONFLICT,"Actualiza los pedidos");
        String cliente=db.sql("SELECT cliente FROM pedidos WHERE id=?").param(id).query(String.class).single();
        eventos.publishEvent(new Aviso(cliente,"Pedido #"+id,siguiente,"Pedidos"));
    }

    void registrarMovimiento(long id, int cantidad, String motivo) {
        db.sql("INSERT INTO movimientos(producto_id,cantidad,motivo,fecha) VALUES (?,?,?,?)").params(id,cantidad,motivo,System.currentTimeMillis()).update();
    }

    @Transactional
    public void mover(long id, int cantidad, String motivo) {
        validar(cantidad!=0 && cantidad>=-100000 && cantidad<=100000 && largo(motivo,3,180),"Movimiento inválido");
        if (db.sql("UPDATE productos SET stock=stock+? WHERE id=? AND stock+? BETWEEN 0 AND 100000").params(cantidad,id,cantidad).update()!=1)
            throw new ResponseStatusException(CONFLICT,"Existencia insuficiente o producto desconocido");
        registrarMovimiento(id,cantidad,motivo.trim());
        if(db.sql("SELECT stock FROM productos WHERE id=?").param(id).query(Integer.class).single()<=5)
            eventos.publishEvent(new Aviso("admin","Stock bajo","Revisa el producto #"+id,"Inventario"));
    }
}
