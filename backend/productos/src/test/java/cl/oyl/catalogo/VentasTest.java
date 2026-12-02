package cl.oyl.catalogo;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:ventas")
class VentasTest {
    @org.springframework.boot.test.context.TestConfiguration
    static class UsuariosDePrueba {
        @org.springframework.context.annotation.Bean @org.springframework.context.annotation.Primary
        ClientesRemotos clientesDePrueba() {
            return new ClientesRemotos(org.springframework.web.client.RestClient.builder()) {
                @Override void verificar(String sesion) { }
            };
        }
    }
    @Autowired VentasController api;
    @Autowired FichaProductoController fichas;
    @Autowired AvisosController avisos;
    private final String admin="Admin 123";
    private final String cliente="Bearer "+UUID.randomUUID();
    FichaProducto producto(int stock) { return new FichaProducto(0,"Nueces","Frutos secos","Nueces de prueba","250 g",3000,stock,true); }
    Comercio.Compra compra(Comercio.Item... items) {
        return new Comercio.Compra(UUID.randomUUID(),"Retiro en tienda","Contacto de prueba", List.of(items));
    }
    @Test void compraRepetidaConservaStockYEstado() throws Exception {
        long id=api.crear(admin,producto(5));
        var orden=compra(new Comercio.Item(id,2,3000));
        long pedido=api.comprar(cliente,orden);
        assertThat(api.comprar(cliente,orden)).isEqualTo(pedido);
        assertThat(fichas.buscar(id).stock()).isEqualTo(3);
        var vista=api.pedidos(cliente).get(0);
        assertThat(vista.pedido().total()).isEqualTo(6000);
        assertThat(vista.lineas()).hasSize(1);
        api.avanzar(admin,pedido,new VentasController.Cambio("Pendiente de Validación"));
        assertThat(api.pedidos(cliente).get(0).pedido().estado()).isEqualTo("Confirmado");
        assertThat(api.pedidos("Bearer "+UUID.randomUUID())).isEmpty();
        assertThat(avisos.recibir(cliente,0,false)).hasSize(2);
        assertThat(avisos.recibir(admin,0,false)).isNotEmpty();
    }
    @Test void rechazoRevierteTodasLasLineas() {
        long primero=api.crear(admin,producto(4)), segundo=api.crear(admin,producto(1));
        assertThatThrownBy(()->api.comprar(cliente,compra(new Comercio.Item(primero,2,3000),new Comercio.Item(segundo,2,3000))))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(fichas.buscar(primero).stock()).isEqualTo(4);
        assertThat(api.pedidos(cliente)).isEmpty();
    }
    @Test void dosClientesCompitenPorLaUltimaUnidad() throws Exception {
        long id=api.crear(admin,producto(1));
        var inicio=new CountDownLatch(1);
        Callable<Boolean> caja=()->{inicio.await();try { api.comprar("Bearer "+UUID.randomUUID(),compra(new Comercio.Item(id,1,3000)));return true; }
            catch(ResponseStatusException e){assertThat(e.getStatusCode().value()).isEqualTo(409);return false;}};
        var pool=Executors.newFixedThreadPool(2);
        try {
            var a=pool.submit(caja);var b=pool.submit(caja);inicio.countDown();
            assertThat(List.of(a.get(),b.get())).containsExactlyInAnyOrder(true,false);
            assertThat(fichas.buscar(id).stock()).isZero();
        } finally {pool.shutdownNow();}
    }
    @Test void inventarioYBajaConservanElHistorial() {
        long id=api.crear(admin,producto(8));
        api.mover(admin,id,new VentasController.Ajuste(-2,"Salida tienda"));
        api.editar(admin,id,producto(100));
        assertThat(fichas.buscar(id).stock()).isEqualTo(6);
        api.retirar(admin,id);
        assertThat(fichas.buscar(id).activo()).isFalse();
        assertThat(api.movimientos(admin)).anyMatch(m->m.productoId()==id && m.cantidad()==-2);
        assertThatThrownBy(()->api.crear(cliente,producto(3))).isInstanceOf(ResponseStatusException.class);
    }
}
