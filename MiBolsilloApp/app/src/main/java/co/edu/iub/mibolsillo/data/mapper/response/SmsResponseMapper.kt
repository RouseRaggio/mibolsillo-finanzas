package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.ConfigSmsResponse
import co.edu.iub.mibolsillo.data.remote.response.DetectadoResponse
import co.edu.iub.mibolsillo.data.remote.response.RemitenteResponse
import co.edu.iub.mibolsillo.domain.model.ConfigSms
import co.edu.iub.mibolsillo.domain.model.GastoDetectado
import co.edu.iub.mibolsillo.domain.model.Remitente

fun RemitenteResponse.toDomain() = Remitente(
    id = id,
    nombre = nombre,
    remitente = remitente,
    activo = activo
)

fun ConfigSmsResponse.toDomain() = ConfigSms(
    activa = activa,
    modo = modo,
    remitentes = (remitentes ?: emptyList()).map { it.toDomain() }
)

fun DetectadoResponse.toDomain() = GastoDetectado(
    id = id,
    banco = banco ?: "",
    tipoMovimiento = tipoMovimiento ?: "COMPRA",
    monto = monto,
    comercio = comercio ?: "",
    fecha = fecha,
    ultimosDigitos = ultimosDigitos,
    estado = estado,
    categoriaId = categoriaId,
    categoriaNombre = categoriaNombre,
    categoriaColor = categoriaColor
)
