package co.edu.iub.mibolsillo.domain.model

data class Reporte(
    val ingresos: Long,
    val gastos: Long,
    val saldo: Long,
    val barras: List<BarraReporte>,
    val porCategoria: List<GastoCategoria>
)

data class BarraReporte(
    val etiqueta: String,
    val ingresos: Long,
    val gastos: Long
)

data class GastoCategoria(
    val categoria: String,
    val color: String,
    val total: Long,
    val porcentaje: Double
)
