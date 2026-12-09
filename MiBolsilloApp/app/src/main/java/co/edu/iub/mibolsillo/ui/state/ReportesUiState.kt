package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Reporte

data class ReportesUiState(
    // "SEMANA", "MES" o "ANIO"
    val periodo: String = "MES",
    val reporte: Reporte? = null,
    val cargando: Boolean = true,
    val error: String? = null
)
