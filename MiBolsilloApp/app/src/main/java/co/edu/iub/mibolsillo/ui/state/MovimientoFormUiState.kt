package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

data class MovimientoFormUiState(
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val editando: Boolean = false,
    val monto: String = "",
    val descripcion: String = "",
    val categorias: List<Categoria> = emptyList(),
    val categoriaId: Long? = null,
    val fecha: String = "",
    val observaciones: String = "",
    val errorMonto: String? = null,
    val errorCategoria: String? = null,
    val errorFecha: String? = null,
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null
)
