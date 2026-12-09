package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

data class CategoriasUiState(
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val categorias: List<Categoria> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    // Mensaje de una acción (por ejemplo el 409 al eliminar una categoría con movimientos)
    val mensaje: String? = null
)
