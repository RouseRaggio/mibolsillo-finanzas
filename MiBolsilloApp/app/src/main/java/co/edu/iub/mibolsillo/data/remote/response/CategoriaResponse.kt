package co.edu.iub.mibolsillo.data.remote.response

data class CategoriaResponse(
    val id: Long,
    val nombre: String?,
    val tipo: String?,
    val descripcion: String?,
    val color: String?,
    val movimientos: Int
)
