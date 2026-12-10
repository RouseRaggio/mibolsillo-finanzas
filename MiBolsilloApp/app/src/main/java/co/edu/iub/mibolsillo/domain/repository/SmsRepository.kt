package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.ConfigSms
import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.model.GastoDetectado
import co.edu.iub.mibolsillo.domain.model.NuevoDetectado
import co.edu.iub.mibolsillo.domain.model.Remitente

interface SmsRepository {
    suspend fun obtenerConfig(): ConfigSms
    suspend fun guardarConfig(activa: Boolean, modo: String): ConfigSms
    suspend fun agregarRemitente(nombre: String, remitente: String): Remitente
    suspend fun cambiarRemitente(id: Long, activo: Boolean): Remitente
    suspend fun eliminarRemitente(id: Long)
    suspend fun enviarDetectado(detectado: NuevoDetectado): GastoDetectado
    suspend fun listarDetectados(estado: String?): List<GastoDetectado>
    suspend fun obtenerDetectado(id: Long): GastoDetectado
    suspend fun confirmarDetectado(id: Long, confirmacion: ConfirmacionGasto)
    suspend fun ignorarDetectado(id: Long)
    suspend fun confirmarTodos(): Int
}
