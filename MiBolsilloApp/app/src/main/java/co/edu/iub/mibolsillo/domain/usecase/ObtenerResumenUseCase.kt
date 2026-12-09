package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.ResumenRepository

class ObtenerResumenUseCase(private val repository: ResumenRepository) {
    suspend operator fun invoke() = repository.obtener()
}
