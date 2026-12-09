package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class ListarDetectadosUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(estado: String?) = repository.listarDetectados(estado)
}
