package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.request.toRequest
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.CategoriaInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.repository.CategoriaRepository
import javax.inject.Inject

class CategoriaRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : CategoriaRepository {

    override suspend fun listar(tipo: TipoMovimiento?): List<Categoria> {
        return api.listarCategorias(sesion.encabezado(), tipo?.name).map { it.toDomain() }
    }

    override suspend fun crear(categoria: CategoriaInput): Categoria {
        return api.crearCategoria(sesion.encabezado(), categoria.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Long, categoria: CategoriaInput): Categoria {
        return api.actualizarCategoria(sesion.encabezado(), id, categoria.toRequest()).toDomain()
    }

    override suspend fun eliminar(id: Long) {
        api.eliminarCategoria(sesion.encabezado(), id)
    }
}
