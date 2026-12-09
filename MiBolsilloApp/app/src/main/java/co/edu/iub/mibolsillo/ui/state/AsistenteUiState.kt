package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.MensajeChat

val SUGERENCIAS_INICIALES = listOf(
    "¿Cuánto he gastado este mes?",
    "Gasté 15000 en almuerzo",
    "¿Cómo voy con mis metas?"
)

data class AsistenteUiState(
    val mensajes: List<MensajeChat> = emptyList(),
    val entrada: String = "",
    val cargandoHistorial: Boolean = false,
    val enviando: Boolean = false,
    val sugerencias: List<String> = SUGERENCIAS_INICIALES
)
