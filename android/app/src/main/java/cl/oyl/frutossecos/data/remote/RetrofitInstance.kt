package cl.oyl.frutossecos.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private val cliente = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:8080/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val ventas: VentasApi by lazy { cliente.create(VentasApi::class.java) }

    val catalogo: CatalogoApi by lazy { cliente.create(CatalogoApi::class.java) }
    val retiros: RetirosApi by lazy { cliente.create(RetirosApi::class.java) }
}
