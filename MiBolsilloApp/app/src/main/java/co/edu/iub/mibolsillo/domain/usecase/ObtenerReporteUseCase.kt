package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.ReporteRepository

class ObtenerReporteUseCase(private val repository: ReporteRepository) {
    suspend operator fun invoke(periodo: String) = repository.obtener(periodo)
}
