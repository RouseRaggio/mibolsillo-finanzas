package co.edu.iub.mibolsillo.data.mapper.request

import co.edu.iub.mibolsillo.data.remote.request.MovimientoRequest
import co.edu.iub.mibolsillo.domain.model.MovimientoInput

fun MovimientoInput.toRequest() = MovimientoRequest(
    tipo = tipo.name,
    monto = monto,
    descripcion = descripcion,
    fecha = fecha,
    categoriaId = categoriaId,
    observaciones = observaciones
)
