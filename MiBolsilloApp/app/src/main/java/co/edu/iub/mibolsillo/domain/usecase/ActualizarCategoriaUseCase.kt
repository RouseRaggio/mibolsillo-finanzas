package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.CategoriaInput
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository

class ActualizarCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(id: Long, categoria: CategoriaInput) =
        repository.actualizar(id, categoria)
}
