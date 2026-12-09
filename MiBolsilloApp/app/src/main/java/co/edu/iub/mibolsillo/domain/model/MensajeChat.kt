package co.edu.iub.mibolsillo.domain.model

data class MensajeChat(
    val id: Long,
    val rol: String,              // "usuario", "asistente" (o "error" si es un aviso local)
    val texto: String,
    val fecha: String,
    val movimientoId: Long?       // si Bolsi registró un movimiento, permite deshacerlo
)
