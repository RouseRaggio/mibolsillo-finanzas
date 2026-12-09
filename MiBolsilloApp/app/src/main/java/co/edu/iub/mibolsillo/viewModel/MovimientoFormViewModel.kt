package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.MovimientoInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.usecase.ActualizarMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.CrearMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarCategoriasUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerMovimientoUseCase
import co.edu.iub.mibolsillo.ui.state.MovimientoFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import javax.inject.Inject

// Formulario único para ingresos y gastos, tanto para crear como para editar
@HiltViewModel
class MovimientoFormViewModel @Inject constructor(
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val obtenerMovimientoUseCase: ObtenerMovimientoUseCase,
    private val crearMovimientoUseCase: CrearMovimientoUseCase,
    private val actualizarMovimientoUseCase: ActualizarMovimientoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(MovimientoFormUiState())
        private set

    private var iniciado = false
    private var id: Long? = null
    private var horaOriginal: LocalTime? = null

    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT)

    // Se llama al abrir la pantalla; solo la primera vez (si se gira el teléfono no se pierde lo escrito)
    fun iniciar(tipo: TipoMovimiento, id: Long?) {
        if (iniciado) return
        iniciado = true
        this.id = id
        uiState = MovimientoFormUiState(
            tipo = tipo,
            editando = id != null,
            fecha = LocalDate.now().format(formatoFecha)
        )
        cargar()
    }

    // GET /categorias?tipo= y, si se edita, GET /movimientos/{id}
    fun cargar() {
        uiState = uiState.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val categorias = listarCategoriasUseCase(uiState.tipo)
                val movimientoId = id
                if (movimientoId != null && uiState.monto.isEmpty()) {
                    val m = obtenerMovimientoUseCase(movimientoId)
                    horaOriginal = try {
                        LocalDateTime.parse(m.fecha).toLocalTime()
                    } catch (e: DateTimeParseException) {
                        null
                    }
                    uiState = uiState.copy(
                        tipo = m.tipo,
                        monto = m.monto.toString(),
                        descripcion = m.descripcion,
                        categoriaId = m.categoriaId,
                        fecha = fechaParaFormulario(m.fecha),
                        observaciones = m.observaciones
                    )
                }
                uiState = uiState.copy(cargando = false, categorias = categorias)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    private fun fechaParaFormulario(fecha: String): String {
        return try {
            LocalDate.parse(fecha.take(10)).format(formatoFecha)
        } catch (e: DateTimeParseException) {
            LocalDate.now().format(formatoFecha)
        }
    }

    fun cambiarMonto(valor: String) {
        // Solo dígitos: los montos son enteros en pesos
        uiState = uiState.copy(monto = valor.filter { it.isDigit() }.take(12), errorMonto = null)
    }

    fun cambiarDescripcion(valor: String) {
        uiState = uiState.copy(descripcion = valor)
    }

    fun elegirCategoria(id: Long) {
        uiState = uiState.copy(categoriaId = id, errorCategoria = null)
    }

    fun cambiarFecha(valor: String) {
        uiState = uiState.copy(fecha = valor.take(10), errorFecha = null)
    }

    fun cambiarObservaciones(valor: String) {
        uiState = uiState.copy(observaciones = valor)
    }

    // POST /movimientos o PUT /movimientos/{id}
    fun guardar(onGuardado: () -> Unit) {
        val s = uiState
        val monto = s.monto.toLongOrNull()
        val errorMonto = if (monto == null || monto <= 0) "Escribe un monto mayor a cero" else null
        val errorCategoria = if (s.categoriaId == null) "Elige una categoría" else null
        val fecha = try {
            LocalDate.parse(s.fecha.trim(), formatoFecha)
        } catch (e: DateTimeParseException) {
            null
        }
        val errorFecha = if (fecha == null) "Usa el formato dd/MM/aaaa, por ejemplo 09/12/2026" else null

        if (errorMonto != null || errorCategoria != null || errorFecha != null) {
            uiState = s.copy(errorMonto = errorMonto, errorCategoria = errorCategoria, errorFecha = errorFecha)
            return
        }

        val hora = (horaOriginal ?: LocalTime.now()).withNano(0)
        val input = MovimientoInput(
            tipo = s.tipo,
            monto = monto!!,
            descripcion = s.descripcion.trim(),
            fecha = LocalDateTime.of(fecha!!, hora).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")),
            categoriaId = s.categoriaId!!,
            observaciones = s.observaciones.trim()
        )

        uiState = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                val movimientoId = id
                if (movimientoId == null) crearMovimientoUseCase(input)
                else actualizarMovimientoUseCase(movimientoId, input)
                uiState = uiState.copy(guardando = false)
                onGuardado()
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, error = mensajeError(e))
            }
        }
    }
}
