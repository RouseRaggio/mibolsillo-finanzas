package co.edu.iub.mibolsillo.domain.model

data class Resumen(
    val saldo: Long,
    val totalIngresos: Long,
    val totalGastos: Long,
    val mes: String,
    val recientes: List<Movimiento>,
    val detectadosPendientes: Int,
    val alertas: List<String>
)
