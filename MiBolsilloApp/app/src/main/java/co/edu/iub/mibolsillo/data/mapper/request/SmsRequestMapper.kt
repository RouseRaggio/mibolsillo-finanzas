package co.edu.iub.mibolsillo.data.mapper.request

import co.edu.iub.mibolsillo.data.remote.request.ConfirmarDetectadoRequest
import co.edu.iub.mibolsillo.data.remote.request.DetectadoRequest
import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.model.NuevoDetectado

fun NuevoDetectado.toRequest() = DetectadoRequest(
    hash = hash,
    banco = banco,
    tipoMovimiento = tipoMovimiento,
    monto = monto,
    comercio = comercio,
    fecha = fecha,
    ultimosDigitos = ultimosDigitos
)

fun ConfirmacionGasto.toRequest() = ConfirmarDetectadoRequest(
    monto = monto,
    descripcion = descripcion,
    categoriaId = categoriaId,
    fecha = fecha,
    guardarRegla = guardarRegla
)
