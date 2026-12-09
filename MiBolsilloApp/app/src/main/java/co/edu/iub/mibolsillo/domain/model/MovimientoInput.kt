package co.edu.iub.mibolsillo.domain.model

data class MovimientoInput(
    val tipo: TipoMovimiento,
    val monto: Long,
    val descripcion: String,
    val fecha: String,
    val categoriaId: Long,
    val observaciones: String
)
