package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.AsistenteApi
import co.edu.iub.mibolsillo.data.remote.request.MensajeRequest
import co.edu.iub.mibolsillo.domain.model.MensajeChat
import co.edu.iub.mibolsillo.domain.model.RespuestaAsistente
import co.edu.iub.mibolsillo.domain.repository.AsistenteRepository
import javax.inject.Inject

class AsistenteRepositoryImpl @Inject constructor(
    private val api: AsistenteApi,
    private val sesion: SesionManager
) : AsistenteRepository {

    override suspend fun enviarMensaje(mensaje: String): RespuestaAsistente {
        return api.enviarMensaje(sesion.encabezado(), MensajeRequest(mensaje)).toDomain()
    }

    override suspend fun obtenerHistorial(): List<MensajeChat> {
        return api.obtenerHistorial(sesion.encabezado()).map { it.toDomain() }
    }

    override suspend fun borrarHistorial() {
        api.borrarHistorial(sesion.encabezado())
    }

    override suspend fun deshacerMovimiento(movimientoId: Long) {
        api.deshacerMovimiento(sesion.encabezado(), movimientoId)
    }
}
