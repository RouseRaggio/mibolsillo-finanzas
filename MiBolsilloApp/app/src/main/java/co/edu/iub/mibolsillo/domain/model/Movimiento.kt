package co.edu.iub.mibolsillo.domain.model

data class Movimiento(
    val id: Long,
    val tipo: TipoMovimiento,
    val monto: Long,
    val descripcion: String,
    val fecha: String,
    val categoriaId: Long,
    val categoriaNombre: String,
    val categoriaColor: String,
    val observaciones: String,
    val origen: String
)
