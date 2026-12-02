package cl.oyl.frutossecos.data.remote

import cl.oyl.frutossecos.data.Producto
import cl.oyl.frutossecos.data.Pedido
import cl.oyl.frutossecos.data.LineaPedido
import cl.oyl.frutossecos.data.Movimiento
import retrofit2.Call
import retrofit2.http.*

data class ItemVenta(val productoId: Long, val cantidad: Int, val precio: Int)
data class PerfilRemoto(val nombre: String)
data class Compra(val solicitud: String, val modalidad: String, val contacto: String, val items: List<ItemVenta>)
data class Venta(val pedido: Pedido, val lineas: List<LineaPedido>)
data class Ajuste(val cantidad: Int, val motivo: String)
data class Cambio(val estado: String)
data class Token(val token: String)

data class AvisoServidor(val id: Long, val titulo: String, val mensaje: String, val destino: String)

interface VentasApi {
    @GET("avisos") suspend fun avisos(@Header("Authorization") sesion: String, @Query("desde") desde: Long,
                                     @Query("esperar") esperar: Boolean): List<AvisoServidor>
    @PUT("usuarios/me") fun guardarPerfil(@Header("Authorization") sesion: String, @Body perfil: PerfilRemoto): Call<Void>
    @GET("catalogo") fun productos(): Call<List<Producto>>
    @POST("productos") fun crear(@Header("Authorization") sesion: String, @Body p: Producto): Call<Long>
    @PUT("productos/{id}") fun editar(@Header("Authorization") sesion: String, @Path("id") id: Long, @Body p: Producto): Call<Void>
    @DELETE("productos/{id}") fun retirar(@Header("Authorization") sesion: String, @Path("id") id: Long): Call<Void>
    @POST("productos/{id}/movimientos") fun mover(@Header("Authorization") sesion: String, @Path("id") id: Long, @Body ajuste: Ajuste): Call<Void>
    @GET("movimientos") fun movimientos(@Header("Authorization") sesion: String): Call<List<Movimiento>>
    @POST("pedidos") fun comprar(@Header("Authorization") sesion: String, @Body compra: Compra): Call<Long>
    @GET("pedidos") fun pedidos(@Header("Authorization") sesion: String): Call<List<Venta>>
    @PUT("pedidos/{id}/estado") fun avanzar(@Header("Authorization") sesion: String, @Path("id") id: Long, @Body cambio: Cambio): Call<Void>
    @PUT("dispositivos") fun registrar(@Header("Authorization") sesion: String, @Body token: Token): Call<Void>
}

internal fun <T> Call<T>.respuesta(): retrofit2.Response<T> {
    val res = execute()
    if (res.code() in 500..599) throw java.io.IOException("Servicio temporalmente no disponible (HTTP ${res.code()})")
    if (!res.isSuccessful) throw retrofit2.HttpException(res)
    return res
}
