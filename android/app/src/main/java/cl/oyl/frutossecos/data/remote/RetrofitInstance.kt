package cl.oyl.frutossecos.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private fun cliente(puerto: Int) = Retrofit.Builder()
        .baseUrl("http://127.0.0.1:$puerto/api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val ventas: VentasApi by lazy { cliente(8081).create(VentasApi::class.java) }

    val catalogo: CatalogoApi by lazy { cliente(8081).create(CatalogoApi::class.java) }
    val retiros: RetirosApi by lazy { cliente(8082).create(RetirosApi::class.java) }
}
