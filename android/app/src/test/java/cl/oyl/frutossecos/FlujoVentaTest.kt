package cl.oyl.frutossecos

import android.app.Application
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import cl.oyl.frutossecos.data.*
import cl.oyl.frutossecos.data.remote.*
import cl.oyl.frutossecos.ui.*
import com.google.gson.Gson
import okhttp3.mockwebserver.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class FlujoVentaTest {
    private lateinit var vm: OylViewModel
    private lateinit var db: OylDatabase
    private lateinit var repo: OylRepository
    private val servidor = MockWebServer()
    private val gson = Gson()
    private val pedidos = mutableListOf<Venta>()
    private val solicitudes = mutableListOf<Compra>()
    private var usuariosDisponible = true
    private var rechazar = false
    private val producto = Producto(1, "Almendras naturales", "Frutos secos", "Almendras sin sal", "250 g", 3490, 25)
    private val catalogo = mutableListOf(producto)
    private val estado get() = vm.estado.value

    @Before fun iniciar() {
        servidor.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val ruta = request.path
                val respuesta = MockResponse().setHeader("Content-Type", "application/json")
                return when {
                    ruta == "/usuarios/me" -> respuesta.setResponseCode(if (usuariosDisponible) 204 else 503)
                    ruta == "/catalogo" && request.method == "GET" -> respuesta.setBody(gson.toJson(catalogo))
                    ruta == "/pedidos" && request.method == "GET" -> respuesta.setBody(gson.toJson(pedidos))
                    ruta == "/movimientos" -> respuesta.setBody("[]")
                    ruta == "/pedidos" && request.method == "POST" -> {
                        val c = gson.fromJson(request.body.readUtf8(), Compra::class.java)
                        solicitudes += c
                        if (rechazar) return respuesta.setResponseCode(409)
                        pedidos += Venta(Pedido(45, 1, total=6980, modalidad=c.modalidad, contacto=c.contacto), listOf(LineaPedido(1,45,1,producto.nombre,3490,2)))
                        respuesta.setResponseCode(201).setBody("45")
                    }
                    ruta == "/productos" && request.method == "POST" -> respuesta.setResponseCode(201).setBody("22")
                    else -> respuesta.setResponseCode(204)
                }
            }
        }
        servidor.start()
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(app,OylDatabase::class.java).allowMainThreadQueries().build()
        val api = Retrofit.Builder().baseUrl(servidor.url("/")).addConverterFactory(GsonConverterFactory.create()).build().create(VentasApi::class.java)
        val prefs = app.getSharedPreferences("ventas",0)
        prefs.edit().clear().commit()
        repo = OylRepository(db,prefs,api)
        vm = OylViewModel(app,repo)
        esperar()
    }

    @After fun cerrar() { db.close(); servidor.shutdown() }

    private fun esperar() {
        val hasta = System.nanoTime()+15_000_000_000L
        while (estado.ocupado && System.nanoTime()<hasta) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
        assertFalse("Operación pendiente", estado.ocupado)
    }

    private fun registrar() {
        vm.abrir(Ruta.Registro)
        vm.cambiarCampo("alias","a")
        vm.registrar("Ana Prueba","ana","ana@example.com","912345678","Santiago","Clave123","Clave123")
        esperar()
        assertEquals("ana",estado.usuario?.alias)
    }

    @Test fun compraUsaPrecioRevisadoYConservaCarritoAlRechazar() {
        vm.agregar(1,1)
        assertEquals(Ruta.Login,estado.ruta)
        vm.cambiarCampo("alias","")
        vm.ingresar("","","Cliente"); esperar()
        assertTrue(estado.errores.containsKey("alias"))
        registrar()
        vm.agregar(1,1); esperar()
        vm.cantidad(1,2); esperar()
        assertEquals(6980L,estado.total)
        vm.abrir(Ruta.Confirmacion); esperar()
        vm.cambiarCampo("contacto","a")
        vm.prepararPago("Retiro en tienda","Contacto de prueba"); esperar()
        assertEquals(Ruta.Pago,estado.ruta)
        vm.abrir(Ruta.PagoFallido); vm.volver()
        assertEquals(2,estado.carrito.single().cantidad)
        rechazar=true
        vm.comprar(); esperar()
        assertTrue(estado.mensaje.orEmpty().contains("stock"))
        rechazar=false
        vm.comprar(); esperar()
        assertEquals(Ruta.PagoExitoso,estado.ruta)
        assertEquals(45L,estado.pedidoCreado)
        assertTrue(estado.carrito.isEmpty())
        assertEquals(2,solicitudes.last().items.single().cantidad)
        assertEquals(45L,estado.lineas.single().pedidoId)
        vm.abrir(Ruta.Perfil); vm.cambiarCampo("nombre","Ana")
        vm.guardarPerfil("Ana Prueba","ana2","ana@example.com","912345678","Santiago",false); esperar()
        vm.guardarAvatar("foto-local"); esperar()
        assertEquals("foto-local",estado.usuario?.avatar)
        vm.salir(); esperar()
        assertNull(estado.usuario)
    }

    @Test fun gestionDeProductosYAccesoPorRol() {
        vm.abrir(Ruta.Inventario); assertTrue(estado.mensaje.orEmpty().contains("exclusivo"))
        vm.ingresar("admin","123","Administrador"); esperar(); assertTrue(estado.esAdmin)
        vm.abrir(Ruta.Productos); vm.cambiarCampo("precio","0")
        vm.guardarProducto(null,"","","","","0","-1","",true); esperar()
        assertTrue(estado.errores.containsKey("nombre"))
        vm.guardarProducto(null,"Nueces","Frutos secos","Nueces peladas","250 g","1500","8","",true); esperar()
        assertNotNull(repo.dao.producto(22))
        vm.abrir(Ruta.Productos,1)
        vm.guardarProducto(1,"Almendras naturales","Frutos secos","Almendras sin sal","250 g","3490","25","foto",true); esperar()
        assertEquals("foto",repo.dao.producto(1)?.imagen)
        vm.abrir(Ruta.Inventario,1); esperar()
        vm.cambiarCampo("cantidad","-1")
        vm.moverStock(1,false,"1","Salida tienda"); esperar()
        assertEquals("Movimiento registrado",estado.mensaje)
        vm.retirar(1); esperar()
        assertEquals("Producto retirado",estado.mensaje)
        vm.leerQr("incorrecto"); assertNull(estado.productoQr)
        vm.leerQr("""{"id":1,"nombre":"Almendras","descripcion":"Prueba","precio":3490}""")
        assertEquals(1L,estado.productoQr?.id)
        val id=repo.dao.guardarAvisoParaPrueba(estado.usuario!!.id)
        vm.leerAviso(id,"Inventario"); esperar()
        assertTrue(repo.dao.avisos(estado.usuario!!.id).single().leido)
        vm.consumirMensaje(); assertNull(estado.mensaje)
    }

    @Test fun historialAnteriorMantieneTransaccionLocalYNoMezclaUsuarios() {
        registrar()
        val usuario = estado.usuario!!
        repo.cantidad(1,2)
        val anterior = repo.dao.comprar(usuario.id,"Retiro en tienda","Contacto de prueba")
        assertEquals(23,repo.dao.producto(1)?.stock)
        repo.dao.avanzarPedido(anterior)
        assertEquals("Confirmado",repo.dao.pedido(anterior)?.estado)
        repo.dao.moverStock(1,usuario.id,-1,"Salida anterior")
        assertEquals(22,repo.dao.producto(1)?.stock)
        vm.actualizar(); esperar()
        assertTrue(estado.pedidos.any { it.id == -anterior })
        vm.salir(); esperar()
        vm.ingresar("ana","Clave123","Cliente"); esperar()
        assertEquals(usuario.id,estado.usuario?.id)
        vm.abrir(Ruta.Confirmacion); esperar()
        vm.prepararPago("Retiro en tienda","x"); esperar()
        assertTrue(estado.errores.containsKey("contacto"))
    }

    @Test fun usuariosCaidoConservaCarritoYPermiteReintentar() {
        registrar()
        vm.agregar(1, 1); esperar()
        usuariosDisponible = false
        try {
            repo.comprar("Retiro en tienda", "Cliente de prueba")
            fail("Debía fallar si usuarios no está disponible")
        } catch (e: java.io.IOException) {
            assertTrue(e.message.orEmpty().contains("503"))
        }
        assertTrue(solicitudes.isEmpty())
        assertEquals(1, repo.dao.carrito(estado.usuario!!.id).single().cantidad)
        usuariosDisponible = true
        assertEquals(45L, repo.comprar("Retiro en tienda", "Cliente de prueba"))
        assertTrue(repo.dao.carrito(estado.usuario!!.id).isEmpty())
    }

    private fun OylDao.guardarAvisoParaPrueba(usuario: Long): Long {
        guardarAviso(Aviso(usuarioId=usuario,titulo="Stock bajo",mensaje="Almendras",destino="Inventario"))
        return avisos(usuario).single().id
    }
}
