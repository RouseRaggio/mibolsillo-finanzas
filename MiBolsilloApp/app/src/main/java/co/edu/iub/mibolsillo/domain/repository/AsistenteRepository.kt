package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.MensajeChat
import co.edu.iub.mibolsillo.domain.model.RespuestaAsistente

interface AsistenteRepository {
    suspend fun enviarMensaje(mensaje: String): RespuestaAsistente
    suspend fun obtenerHistorial(): List<MensajeChat>
    suspend fun borrarHistorial()
    suspend fun deshacerMovimiento(movimientoId: Long)
}
