package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.usecase.EliminarCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarCategoriasUseCase
import co.edu.iub.mibolsillo.ui.state.CategoriasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriasViewModel @Inject constructor(
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val eliminarCategoriaUseCase: EliminarCategoriaUseCase
) : ViewModel() {

    var uiState by mutableStateOf(CategoriasUiState())
        private set

    // GET /categorias (se traen las dos y la pestaña filtra)
    fun cargar() {
        uiState = uiState.copy(cargando = uiState.categorias.isEmpty(), error = null)
        viewModelScope.launch {
            try {
                val lista = listarCategoriasUseCase(null)
                uiState = uiState.copy(cargando = false, categorias = lista)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    fun cambiarTipo(tipo: TipoMovimiento) {
        uiState = uiState.copy(tipo = tipo)
    }

    fun visibles(): List<Categoria> = uiState.categorias.filter { it.tipo == uiState.tipo }

    // DELETE /categorias/{id}: si tiene movimientos el servidor responde 409 con el motivo
    fun eliminar(categoria: Categoria) {
        viewModelScope.launch {
            try {
                eliminarCategoriaUseCase(categoria.id)
                uiState = uiState.copy(mensaje = "Categoría eliminada")
                cargar()
            } catch (e: Exception) {
                uiState = uiState.copy(mensaje = mensajeError(e))
            }
        }
    }

    fun mensajeMostrado() {
        uiState = uiState.copy(mensaje = null)
    }
}
