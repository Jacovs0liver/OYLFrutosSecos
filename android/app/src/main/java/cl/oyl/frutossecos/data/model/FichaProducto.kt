package cl.oyl.frutossecos.data.model

data class FichaProducto(
    val id: Long,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val presentacion: String
)
