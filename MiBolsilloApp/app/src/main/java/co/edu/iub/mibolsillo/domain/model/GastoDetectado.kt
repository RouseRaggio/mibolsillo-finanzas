package co.edu.iub.mibolsillo.domain.model

// Gasto que la app encontró en un SMS bancario (aún puede estar por revisar)
data class GastoDetectado(
    val id: Long,
    val banco: String,
    val tipoMovimiento: String,   // COMPRA, RETIRO, TRANSFERENCIA o PAGO
    val monto: Long,
    val comercio: String,
    val fecha: String,            // "2026-12-09T12:41:00"
    val ultimosDigitos: String?,
    val estado: String,           // POR_REVISAR, REGISTRADO o IGNORADO
    val categoriaId: Long?,
    val categoriaNombre: String?,
    val categoriaColor: String?
)
