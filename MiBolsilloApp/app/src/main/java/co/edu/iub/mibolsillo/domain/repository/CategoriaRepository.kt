package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.CategoriaInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

interface CategoriaRepository {
    suspend fun listar(tipo: TipoMovimiento?): List<Categoria>
    suspend fun crear(categoria: CategoriaInput): Categoria
    suspend fun actualizar(id: Long, categoria: CategoriaInput): Categoria
    suspend fun eliminar(id: Long)
}
