package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.GastoDetectado

data class RevisarGastoUiState(
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
    val detectado: GastoDetectado? = null,
    val categorias: List<Categoria> = emptyList(),
    val categoriaId: Long? = null,
    val descripcion: String = "",
    val fecha: String = "",                // texto "dd/MM/yyyy HH:mm"
    val guardarRegla: Boolean = false
)
