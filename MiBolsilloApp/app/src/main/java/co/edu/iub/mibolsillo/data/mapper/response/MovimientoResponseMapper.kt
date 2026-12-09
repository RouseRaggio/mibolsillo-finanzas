package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.MovimientoResponse
import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

fun MovimientoResponse.toDomain() = Movimiento(
    id = id,
    tipo = if (tipo == "INGRESO") TipoMovimiento.INGRESO else TipoMovimiento.GASTO,
    monto = monto,
    descripcion = descripcion ?: "",
    fecha = fecha ?: "",
    categoriaId = categoriaId,
    categoriaNombre = categoriaNombre ?: "",
    categoriaColor = categoriaColor ?: "#95A5A6",
    observaciones = observaciones ?: "",
    origen = origen ?: "MANUAL"
)
