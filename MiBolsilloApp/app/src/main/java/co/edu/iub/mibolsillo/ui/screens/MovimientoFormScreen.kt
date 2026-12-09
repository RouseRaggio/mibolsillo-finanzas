package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.ui.components.CirculoColor
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.viewModel.MovimientoFormViewModel

// Misma pantalla para ingreso y gasto; si id no es null se está editando
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MovimientoFormScreen(
    tipo: TipoMovimiento,
    id: Long?,
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: MovimientoFormViewModel = hiltViewModel()
) {
    LaunchedEffect(tipo, id) { viewModel.iniciar(tipo, id) }
    val estado = viewModel.uiState
    val esIngreso = estado.tipo == TipoMovimiento.INGRESO

    val titulo = when {
        estado.editando && esIngreso -> "Editar ingreso"
        estado.editando -> "Editar gasto"
        esIngreso -> "Nuevo ingreso"
        else -> "Nuevo gasto"
    }

    Scaffold(topBar = { BarraSuperior(titulo, onVolver) }) { padding ->
        if (estado.cargando && estado.categorias.isEmpty()) {
            Cargando(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            CampoTexto(
                valor = estado.monto,
                onCambio = viewModel::cambiarMonto,
                etiqueta = "Monto ($)",
                error = estado.errorMonto,
                teclado = KeyboardType.Number
            )
            CampoTexto(
                valor = estado.descripcion,
                onCambio = viewModel::cambiarDescripcion,
                etiqueta = "Descripción"
            )
            Text("Categoría", style = MaterialTheme.typography.titleSmall)
            if (estado.categorias.isEmpty()) {
                Text(
                    "No hay categorías. Crea una desde Categorías.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                estado.categorias.forEach { categoria ->
                    FilterChip(
                        selected = estado.categoriaId == categoria.id,
                        onClick = { viewModel.elegirCategoria(categoria.id) },
                        label = { Text(categoria.nombre) },
                        leadingIcon = { CirculoColor(hex = categoria.color, tamano = 14.dp) }
                    )
                }
            }
            if (estado.errorCategoria != null) {
                Text(
                    estado.errorCategoria,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(8.dp))
            CampoTexto(
                valor = estado.fecha,
                onCambio = viewModel::cambiarFecha,
                etiqueta = "Fecha (dd/MM/aaaa)",
                error = estado.errorFecha,
                teclado = KeyboardType.Number
            )
            CampoTexto(
                valor = estado.observaciones,
                onCambio = viewModel::cambiarObservaciones,
                etiqueta = "Observaciones (opcional)",
                unaLinea = false
            )
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { viewModel.guardar(onGuardado) },
                enabled = !estado.guardando,
                colors = if (esIngreso) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (esIngreso) "Guardar ingreso" else "Guardar gasto")
                }
            }
        }
    }
}
