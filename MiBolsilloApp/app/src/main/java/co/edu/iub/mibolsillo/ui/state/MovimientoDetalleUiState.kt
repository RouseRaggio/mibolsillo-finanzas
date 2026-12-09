package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Movimiento

data class MovimientoDetalleUiState(
    val movimiento: Movimiento? = null,
    val cargando: Boolean = true,
    val eliminando: Boolean = false,
    val error: String? = null
)
