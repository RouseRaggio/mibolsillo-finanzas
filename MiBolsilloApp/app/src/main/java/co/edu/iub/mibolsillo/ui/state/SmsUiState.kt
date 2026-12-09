package co.edu.iub.mibolsillo.ui.state

import co.edu.iub.mibolsillo.domain.model.ConfigSms

data class SmsUiState(
    val config: ConfigSms? = null,
    val cargando: Boolean = false,
    val activando: Boolean = false,
    val importando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val permisoDenegado: Boolean = false
)
