package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository

class EliminarCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(id: Long) = repository.eliminar(id)
}
