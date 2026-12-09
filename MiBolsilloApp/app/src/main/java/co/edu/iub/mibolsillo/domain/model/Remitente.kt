package co.edu.iub.mibolsillo.domain.model

// Número o nombre desde el que llegan los SMS de un banco
data class Remitente(
    val id: Long,
    val nombre: String,
    val remitente: String,
    val activo: Boolean
)
