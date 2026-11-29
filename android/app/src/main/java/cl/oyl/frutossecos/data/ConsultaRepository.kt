package cl.oyl.frutossecos.data

import cl.oyl.frutossecos.data.remote.CatalogoApi
import cl.oyl.frutossecos.data.remote.RetirosApi
import cl.oyl.frutossecos.data.remote.RetrofitInstance

class ConsultaRepository(
    private val catalogo: CatalogoApi = RetrofitInstance.catalogo,
    private val retiros: RetirosApi = RetrofitInstance.retiros
) {
    suspend fun getProducto(id: Long) = catalogo.getProducto(id)
    suspend fun getPuntos() = retiros.getPuntos()
}
