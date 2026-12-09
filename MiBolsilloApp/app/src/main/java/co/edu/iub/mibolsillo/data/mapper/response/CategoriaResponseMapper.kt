package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.CategoriaResponse
import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

fun CategoriaResponse.toDomain() = Categoria(
    id = id,
    nombre = nombre ?: "",
    tipo = if (tipo == "INGRESO") TipoMovimiento.INGRESO else TipoMovimiento.GASTO,
    descripcion = descripcion ?: "",
    color = color ?: "#95A5A6",
    movimientos = movimientos
)
