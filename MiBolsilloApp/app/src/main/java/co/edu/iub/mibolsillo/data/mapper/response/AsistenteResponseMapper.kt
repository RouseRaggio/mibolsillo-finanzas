package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.MensajeChatResponse
import co.edu.iub.mibolsillo.data.remote.response.RespuestaAsistenteResponse
import co.edu.iub.mibolsillo.domain.model.MensajeChat
import co.edu.iub.mibolsillo.domain.model.RespuestaAsistente

fun MensajeChatResponse.toDomain() = MensajeChat(
    id = id,
    rol = rol,
    texto = texto,
    fecha = fecha ?: "",
    movimientoId = movimientoId
)

fun RespuestaAsistenteResponse.toDomain() = RespuestaAsistente(
    respuesta = respuesta,
    movimientoId = movimientoId,
    sugerencias = sugerencias ?: emptyList()
)
