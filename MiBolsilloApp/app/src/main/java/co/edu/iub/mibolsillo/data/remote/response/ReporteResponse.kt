package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class ReporteResponse(
    val ingresos: Long,
    val gastos: Long,
    val saldo: Long,
    val barras: List<BarraResponse>?,
    @SerializedName("por_categoria") val porCategoria: List<PorCategoriaResponse>?
)

data class BarraResponse(
    val etiqueta: String?,
    val ingresos: Long,
    val gastos: Long
)

data class PorCategoriaResponse(
    val categoria: String?,
    val color: String?,
    val total: Long,
    val porcentaje: Double
)
