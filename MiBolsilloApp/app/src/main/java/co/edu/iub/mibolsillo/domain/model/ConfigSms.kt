package co.edu.iub.mibolsillo.domain.model

data class ConfigSms(
    val activa: Boolean,
    val modo: String,             // CONFIRMAR o AUTOMATICO
    val remitentes: List<Remitente>
)
