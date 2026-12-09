package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class ResumenResponse(
    val saldo: Long,
    @SerializedName("total_ingresos") val totalIngresos: Long,
    @SerializedName("total_gastos") val totalGastos: Long,
    val mes: String?,
    val recientes: List<MovimientoResponse>?,
    @SerializedName("detectados_pendientes") val detectadosPendientes: Int,
    val alertas: List<String>?
)
