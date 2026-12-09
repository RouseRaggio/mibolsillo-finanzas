package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

data class CategoriaFormUiState(
    val editando: Boolean = false,
    val nombre: String = "",
    val tipo: TipoMovimiento = TipoMovimiento.GASTO,
    val descripcion: String = "",
    val color: String = COLORES_CATEGORIA.first(),
    val errorNombre: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
)

// Los 6 colores que se pueden elegir para una categoría
val COLORES_CATEGORIA = listOf("#E67E22", "#3498DB", "#9B59B6", "#E74C3C", "#1ABC9C", "#F1C40F")
