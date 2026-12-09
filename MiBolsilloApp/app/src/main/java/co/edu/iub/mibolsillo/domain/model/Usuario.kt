package co.edu.iub.mibolsillo.domain.model

data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val moneda: String,
    val notificaciones: Boolean,
    val modoOscuro: Boolean
)
