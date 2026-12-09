package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.Reporte

interface ReporteRepository {
    // periodo: "SEMANA", "MES" o "ANIO"
    suspend fun obtener(periodo: String): Reporte
}
