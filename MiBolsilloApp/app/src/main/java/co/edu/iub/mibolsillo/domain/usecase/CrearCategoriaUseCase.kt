package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.CategoriaInput
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository

class CrearCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(categoria: CategoriaInput) = repository.crear(categoria)
}
