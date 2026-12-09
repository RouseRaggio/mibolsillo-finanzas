package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.ResumenResponse
import co.edu.iub.mibolsillo.domain.model.Resumen

fun ResumenResponse.toDomain() = Resumen(
    saldo = saldo,
    totalIngresos = totalIngresos,
    totalGastos = totalGastos,
    mes = mes ?: "",
    recientes = recientes.orEmpty().map { it.toDomain() },
    detectadosPendientes = detectadosPendientes,
    alertas = alertas.orEmpty()
)
