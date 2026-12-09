package co.edu.iub.mibolsillo.domain.model

data class CategoriaInput(
    val nombre: String,
    val tipo: TipoMovimiento,
    val descripcion: String,
    val color: String
)
