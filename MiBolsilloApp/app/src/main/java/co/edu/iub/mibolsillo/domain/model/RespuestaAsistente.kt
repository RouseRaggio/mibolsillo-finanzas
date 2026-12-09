package co.edu.iub.mibolsillo.domain.model

data class RespuestaAsistente(
    val respuesta: String,
    val movimientoId: Long?,
    val sugerencias: List<String>
)
