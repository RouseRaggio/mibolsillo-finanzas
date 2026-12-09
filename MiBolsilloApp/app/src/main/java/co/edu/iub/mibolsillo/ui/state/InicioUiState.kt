package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.Resumen

data class InicioUiState(
    val nombre: String = "",
    val resumen: Resumen? = null,
    val cargando: Boolean = true,
    val error: String? = null
)
