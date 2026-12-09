package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.CategoriaInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.usecase.ActualizarCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.CrearCategoriaUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarCategoriasUseCase
import co.edu.iub.mibolsillo.ui.state.CategoriaFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriaFormViewModel @Inject constructor(
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val crearCategoriaUseCase: CrearCategoriaUseCase,
    private val actualizarCategoriaUseCase: ActualizarCategoriaUseCase
) : ViewModel() {

    var uiState by mutableStateOf(CategoriaFormUiState())
        private set

    private var iniciado = false
    private var id: Long? = null

    // Si id no es null se edita: no hay GET /categorias/{id}, así que se busca en la lista
    fun iniciar(tipo: TipoMovimiento, id: Long?) {
        if (iniciado) return
        iniciado = true
        this.id = id
        uiState = CategoriaFormUiState(tipo = tipo, editando = id != null, cargando = id != null)
        if (id == null) return
        viewModelScope.launch {
            try {
                val categoria = listarCategoriasUseCase(null).firstOrNull { it.id == id }
                if (categoria != null) {
                    uiState = uiState.copy(
                        cargando = false,
                        nombre = categoria.nombre,
                        tipo = categoria.tipo,
                        descripcion = categoria.descripcion,
                        color = categoria.color
                    )
                } else {
                    uiState = uiState.copy(cargando = false, error = "La categoría ya no existe")
                }
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    fun cambiarNombre(valor: String) {
        uiState = uiState.copy(nombre = valor, errorNombre = null)
    }

    fun cambiarTipo(tipo: TipoMovimiento) {
        uiState = uiState.copy(tipo = tipo)
    }

    fun cambiarDescripcion(valor: String) {
        uiState = uiState.copy(descripcion = valor)
    }

    fun cambiarColor(color: String) {
        uiState = uiState.copy(color = color)
    }

    // POST /categorias o PUT /categorias/{id}
    fun guardar(onGuardado: () -> Unit) {
        val s = uiState
        if (s.nombre.isBlank()) {
            uiState = s.copy(errorNombre = "Escribe el nombre de la categoría")
            return
        }
        val input = CategoriaInput(s.nombre.trim(), s.tipo, s.descripcion.trim(), s.color)
        uiState = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val categoriaId = id
                if (categoriaId == null) crearCategoriaUseCase(input)
                else actualizarCategoriaUseCase(categoriaId, input)
                uiState = uiState.copy(guardando = false)
                onGuardado()
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, error = mensajeError(e))
            }
        }
    }
}
