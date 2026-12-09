package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.ReporteResponse
import co.edu.iub.mibolsillo.domain.model.BarraReporte
import co.edu.iub.mibolsillo.domain.model.GastoCategoria
import co.edu.iub.mibolsillo.domain.model.Reporte

fun ReporteResponse.toDomain() = Reporte(
    ingresos = ingresos,
    gastos = gastos,
    saldo = saldo,
    barras = barras.orEmpty().map {
        BarraReporte(etiqueta = it.etiqueta ?: "", ingresos = it.ingresos, gastos = it.gastos)
    },
    porCategoria = porCategoria.orEmpty().map {
        GastoCategoria(
            categoria = it.categoria ?: "",
            color = it.color ?: "#95A5A6",
            total = it.total,
            porcentaje = it.porcentaje
        )
    }
)
