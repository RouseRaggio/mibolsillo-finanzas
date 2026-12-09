package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.GastoDetectado

data class DetectadosUiState(
    val todos: List<GastoDetectado> = emptyList(),
    val estado: String = "POR_REVISAR",   // POR_REVISAR, REGISTRADO o IGNORADO
    val cargando: Boolean = false,
    val procesando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
) {
    val visibles: List<GastoDetectado> get() = todos.filter { it.estado == estado }
    val cantidadPorRevisar: Int get() = todos.count { it.estado == "POR_REVISAR" }
    val cantidadRegistrados: Int get() = todos.count { it.estado == "REGISTRADO" }
    val cantidadIgnorados: Int get() = todos.count { it.estado == "IGNORADO" }
}
