package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.AlMostrarse
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.CirculoColor
import co.edu.iub.mibolsillo.ui.components.ErrorConReintento
import co.edu.iub.mibolsillo.ui.components.colorDeTipo
import co.edu.iub.mibolsillo.ui.components.fechaCorta
import co.edu.iub.mibolsillo.ui.components.montoConSigno
import co.edu.iub.mibolsillo.viewModel.MovimientoDetalleViewModel

@Composable
fun MovimientoDetalleScreen(
    id: Long,
    onVolver: () -> Unit,
    onEditar: (TipoMovimiento, Long) -> Unit,
    onEliminado: () -> Unit,
    viewModel: MovimientoDetalleViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState
    var confirmando by remember { mutableStateOf(false) }

    // Al volver de editar se recarga para ver los cambios
    AlMostrarse { viewModel.cargar(id) }

    Scaffold(topBar = { BarraSuperior("Detalle del movimiento", onVolver) }) { padding ->
        val movimiento = estado.movimiento
        when {
            movimiento != null -> Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        CirculoColor(
                            hex = movimiento.categoriaColor,
                            tamano = 56.dp,
                            letra = movimiento.categoriaNombre.take(1).uppercase()
                        )
                        Text(
                            text = montoConSigno(movimiento.tipo, movimiento.monto),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorDeTipo(movimiento.tipo)
                        )
                        Text(
                            text = if (movimiento.tipo == TipoMovimiento.INGRESO) "Ingreso" else "Gasto",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Dato("Descripción", movimiento.descripcion.ifBlank { "Sin descripción" })
                        Dato("Categoría", movimiento.categoriaNombre)
                        Dato("Fecha", fechaCorta(movimiento.fecha))
                        Dato("Observaciones", movimiento.observaciones.ifBlank { "Sin observaciones" })
                        Dato("Origen", origenTexto(movimiento))
                    }
                }
                if (estado.error != null) {
                    Text(estado.error, color = MaterialTheme.colorScheme.error)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { onEditar(movimiento.tipo, movimiento.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(painterResource(R.drawable.ic_editar), contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Editar")
                    }
                    Button(
                        onClick = { confirmando = true },
                        enabled = !estado.eliminando,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(painterResource(R.drawable.ic_eliminar), contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Eliminar")
                    }
                }
            }
            estado.cargando -> Cargando(Modifier.padding(padding))
            else -> ErrorConReintento(
                mensaje = estado.error ?: "No se pudo cargar el movimiento",
                onReintentar = { viewModel.cargar(id) },
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (confirmando) {
        AlertDialog(
            onDismissRequest = { confirmando = false },
            title = { Text("Eliminar movimiento") },
            text = { Text("¿Seguro que quieres eliminar este movimiento? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmando = false
                    viewModel.eliminar(id, onEliminado)
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmando = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun Dato(titulo: String, valor: String) {
    Column {
        Text(
            titulo,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun origenTexto(movimiento: Movimiento): String = when (movimiento.origen) {
    "SMS" -> "Detectado por SMS"
    "ASISTENTE" -> "Registrado con el asistente Bolsi"
    else -> "Registro manual"
}
