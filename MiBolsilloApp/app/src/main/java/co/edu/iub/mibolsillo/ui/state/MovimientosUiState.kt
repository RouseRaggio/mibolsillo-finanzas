package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import java.time.YearMonth

data class MovimientosUiState(
    // null = todos, INGRESO = pestaña Ingresos, GASTO = pestaña Gastos
    val tipo: TipoMovimiento? = null,
    val busqueda: String = "",
    val mes: YearMonth = YearMonth.now(),
    val movimientos: List<Movimiento> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)
