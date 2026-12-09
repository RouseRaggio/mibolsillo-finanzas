package co.edu.iub.mibolsillo.domain.model

data class Categoria(
    val id: Long,
    val nombre: String,
    val tipo: TipoMovimiento,
    val descripcion: String,
    val color: String,
    val movimientos: Int
)
