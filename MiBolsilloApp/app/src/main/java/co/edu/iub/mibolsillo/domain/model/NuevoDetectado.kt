package co.edu.iub.mibolsillo.domain.model

// Datos que se envían al servidor por cada compra leída (nunca el texto completo del SMS)
data class NuevoDetectado(
    val hash: String,
    val banco: String,
    val tipoMovimiento: String,
    val monto: Long,
    val comercio: String,
    val fecha: String,
    val ultimosDigitos: String?
)
