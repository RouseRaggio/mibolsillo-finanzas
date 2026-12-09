package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class ConfirmarDetectadoUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(id: Long, confirmacion: ConfirmacionGasto) =
        repository.confirmarDetectado(id, confirmacion)
}
