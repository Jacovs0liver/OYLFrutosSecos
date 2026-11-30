package cl.oyl.frutossecos

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import cl.oyl.frutossecos.data.OylDatabase
import cl.oyl.frutossecos.data.OylRepository
import cl.oyl.frutossecos.data.remote.RetrofitInstance
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.util.UUID

class VentaRemotaTest {
    @Test fun clienteCompraYAdministradorActualizaDesdeOtraBaseLocal() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("servidores") == "1")
        val app = ApplicationProvider.getApplicationContext<Context>()
        val id = UUID.randomUUID().toString().take(8)
        val clienteDb = Room.inMemoryDatabaseBuilder(app,OylDatabase::class.java).build()
        val adminDb = Room.inMemoryDatabaseBuilder(app,OylDatabase::class.java).build()
        val cliente = OylRepository(clienteDb, app.getSharedPreferences("prueba-cliente-$id",0))
        val admin = OylRepository(adminDb, app.getSharedPreferences("prueba-admin-$id",0))
        try {
            admin.iniciar()
            admin.ingresar("admin","123","Administrador")
            admin.guardarProducto(null,"Nueces $id","Frutos secos","Nueces de prueba","250 g","1200","6","",true)
            admin.sincronizarProductos()
            val producto = admin.dao.productos().first { it.nombre == "Nueces $id" }
            admin.guardarProducto(producto.id,producto.nombre,producto.categoria,"Nueces seleccionadas","250 g","1300","6","",true)
            cliente.iniciar()
            cliente.registrar("Cliente Prueba","cliente$id","cliente@example.com","912345678","Santiago","Demo123","Demo123")
            cliente.sincronizarProductos()
            cliente.cantidad(producto.id,2)
            val pedido = cliente.comprar("Retiro en tienda","Contacto de prueba")
            assertEquals(2600L,cliente.ventas().first { it.pedido.id == pedido }.pedido.total)
            admin.sincronizarProductos()
            assertEquals(4,admin.dao.producto(producto.id)?.stock)
            admin.avanzarPedido(pedido,"Pendiente de Validación")
            assertEquals("Confirmado",cliente.ventas().first { it.pedido.id==pedido }.pedido.estado)
            val avisos = runBlocking { RetrofitInstance.ventas.avisos(cliente.sesion(),0,false) }
            assertTrue(avisos.any { it.mensaje=="Confirmado" })
            admin.moverStock(producto.id,true,"1","Reposición")
            cliente.sincronizarProductos()
            assertEquals(5,cliente.dao.producto(producto.id)?.stock)
            admin.retirar(producto.id)
            cliente.sincronizarProductos()
            assertFalse(cliente.dao.producto(producto.id)!!.activo)
        } finally {
            clienteDb.close()
            adminDb.close()
        }
    }
}
