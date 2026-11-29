package cl.oyl.frutossecos.data.remote

import cl.oyl.frutossecos.data.PuntoRetiro
import cl.oyl.frutossecos.data.model.FichaProducto
import retrofit2.http.GET
import retrofit2.http.Path

interface CatalogoApi {
    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: Long): FichaProducto
}

interface RetirosApi {
    @GET("puntos")
    suspend fun getPuntos(): List<PuntoRetiro>
}
