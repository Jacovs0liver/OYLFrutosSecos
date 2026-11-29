package cl.oyl.frutossecos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oyl.frutossecos.data.ConsultaRepository
import cl.oyl.frutossecos.data.PuntoRetiro
import cl.oyl.frutossecos.data.model.FichaProducto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ConsultaUiState<T>(
    val cargando: Boolean = false,
    val datos: T? = null,
    val error: String? = null
)

class ConsultaViewModel(private val repo: ConsultaRepository = ConsultaRepository()) : ViewModel() {
    private val ficha = MutableStateFlow(ConsultaUiState<FichaProducto>())
    private val puntos = MutableStateFlow(ConsultaUiState<List<PuntoRetiro>>())
    val estadoFicha = ficha.asStateFlow()
    val estadoPuntos = puntos.asStateFlow()
    private var consultaFicha: Job? = null
    private var consultaPuntos: Job? = null

    fun cargarFicha(id: Long, nombre: String) {
        consultaFicha?.cancel()
        consultaFicha = consultar(ficha) {
            val producto = repo.getProducto(id)
            if (producto.id != id || !producto.nombre.equals(nombre, ignoreCase = true)) {
                throw FichaLocal()
            }
            producto
        }
    }

    fun cargarPuntos() {
        consultaPuntos?.cancel()
        consultaPuntos = consultar(puntos) { repo.getPuntos() }
    }

    private fun <T> consultar(estado: MutableStateFlow<ConsultaUiState<T>>, cargar: suspend () -> T): Job {
        estado.value = ConsultaUiState(cargando = true)
        return viewModelScope.launch {
            try {
                estado.value = ConsultaUiState(datos = cargar())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val mensaje = if (e is FichaLocal || (e is HttpException && e.code() == 404)) {
                    "Sin registro en el catálogo central."
                } else {
                    "Servicio sin conexión. Se muestran los datos locales."
                }
                estado.value = ConsultaUiState(error = mensaje)
            }
        }
    }

    private class FichaLocal : Exception()
}
