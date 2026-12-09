package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository

class ListarCategoriasUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(tipo: TipoMovimiento?): List<Categoria> = repository.listar(tipo)
}
