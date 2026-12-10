package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.request.toRequest
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.SmsApi
import co.edu.iub.mibolsillo.data.remote.request.ConfigSmsRequest
import co.edu.iub.mibolsillo.data.remote.request.RemitenteActivoRequest
import co.edu.iub.mibolsillo.data.remote.request.RemitenteRequest
import co.edu.iub.mibolsillo.domain.model.ConfigSms
import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.model.GastoDetectado
import co.edu.iub.mibolsillo.domain.model.NuevoDetectado
import co.edu.iub.mibolsillo.domain.model.Remitente
import co.edu.iub.mibolsillo.domain.repository.SmsRepository
import javax.inject.Inject

class SmsRepositoryImpl @Inject constructor(
    private val api: SmsApi,
    private val sesion: SesionManager
) : SmsRepository {

    override suspend fun obtenerConfig(): ConfigSms {
        return api.obtenerConfig(sesion.encabezado()).toDomain()
    }

    override suspend fun guardarConfig(activa: Boolean, modo: String): ConfigSms {
        return api.guardarConfig(sesion.encabezado(), ConfigSmsRequest(activa, modo)).toDomain()
    }

    override suspend fun agregarRemitente(nombre: String, remitente: String): Remitente {
        return api.agregarRemitente(sesion.encabezado(), RemitenteRequest(nombre, remitente)).toDomain()
    }

    override suspend fun eliminarRemitente(id: Long) {
        api.eliminarRemitente(sesion.encabezado(), id)
    }

    override suspend fun cambiarRemitente(id: Long, activo: Boolean): Remitente {
        return api.cambiarRemitente(sesion.encabezado(), id, RemitenteActivoRequest(activo)).toDomain()
    }

    override suspend fun enviarDetectado(detectado: NuevoDetectado): GastoDetectado {
        return api.enviarDetectado(sesion.encabezado(), detectado.toRequest()).toDomain()
    }

    override suspend fun listarDetectados(estado: String?): List<GastoDetectado> {
        return api.listarDetectados(sesion.encabezado(), estado).map { it.toDomain() }
    }

    override suspend fun obtenerDetectado(id: Long): GastoDetectado {
        return api.obtenerDetectado(sesion.encabezado(), id).toDomain()
    }

    override suspend fun confirmarDetectado(id: Long, confirmacion: ConfirmacionGasto) {
        api.confirmarDetectado(sesion.encabezado(), id, confirmacion.toRequest())
    }

    override suspend fun ignorarDetectado(id: Long) {
        api.ignorarDetectado(sesion.encabezado(), id)
    }

    override suspend fun confirmarTodos(): Int {
        return api.confirmarTodos(sesion.encabezado()).registrados
    }
}
