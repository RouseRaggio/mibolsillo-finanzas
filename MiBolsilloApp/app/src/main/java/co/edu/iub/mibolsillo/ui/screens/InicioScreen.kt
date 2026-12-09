package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.Resumen
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.AlMostrarse
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.ErrorConReintento
import co.edu.iub.mibolsillo.ui.components.MovimientoItem
import co.edu.iub.mibolsillo.ui.components.TextoVacio
import co.edu.iub.mibolsillo.ui.components.formatoPesos
import co.edu.iub.mibolsillo.ui.components.nombreMes
import co.edu.iub.mibolsillo.ui.theme.Ambar
import co.edu.iub.mibolsillo.ui.theme.Verde
import co.edu.iub.mibolsillo.viewModel.InicioViewModel

@Composable
fun InicioScreen(
    onNuevoMovimiento: (TipoMovimiento) -> Unit,
    onVerTodo: () -> Unit,
    onDetectados: () -> Unit,
    onAsistente: () -> Unit,
    onMovimiento: (Long) -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState

    AlMostrarse { viewModel.cargar() }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAsistente,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(painterResource(R.drawable.ic_asistente), contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Pregúntale a Bolsi")
            }
        }
    ) { padding ->
        val resumen = estado.resumen
        when {
            resumen != null -> ContenidoInicio(
                nombre = estado.nombre,
                resumen = resumen,
                error = estado.error,
                onNuevoMovimiento = onNuevoMovimiento,
                onVerTodo = onVerTodo,
                onDetectados = onDetectados,
                onMovimiento = onMovimiento,
                contentPadding = padding
            )
            estado.cargando -> Cargando(Modifier.padding(padding))
            else -> ErrorConReintento(
                mensaje = estado.error ?: "No se pudo cargar el resumen",
                onReintentar = viewModel::cargar,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun ContenidoInicio(
    nombre: String,
    resumen: Resumen,
    error: String?,
    onNuevoMovimiento: (TipoMovimiento) -> Unit,
    onVerTodo: () -> Unit,
    onDetectados: () -> Unit,
    onMovimiento: (Long) -> Unit,
    contentPadding: PaddingValues
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Hola, $nombre",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        if (error != null) {
            item { Text(error, color = MaterialTheme.colorScheme.error) }
        }
        // Tarjeta verde con el saldo del mes
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Verde),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Saldo disponible", color = Color.White.copy(alpha = 0.85f))
                    Text(
                        text = formatoPesos(resumen.saldo),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(nombreMes(resumen.mes), color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaTotal(
                    titulo = "Ingresos",
                    monto = resumen.totalIngresos,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TarjetaTotal(
                    titulo = "Gastos",
                    monto = resumen.totalGastos,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onNuevoMovimiento(TipoMovimiento.INGRESO) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(painterResource(R.drawable.ic_agregar), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ingreso")
                }
                Button(
                    onClick = { onNuevoMovimiento(TipoMovimiento.GASTO) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(painterResource(R.drawable.ic_quitar), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gasto")
                }
            }
        }
        // Aviso de gastos detectados por SMS
        if (resumen.detectadosPendientes > 0) {
            item {
                val n = resumen.detectadosPendientes
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDetectados)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_sms), contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (n == 1) "1 gasto detectado por SMS" else "$n gastos detectados por SMS",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(painterResource(R.drawable.ic_siguiente), contentDescription = null)
                    }
                }
            }
        }
        // Alertas de metas
        items(resumen.alertas) { alerta ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Ambar.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_alerta),
                        contentDescription = null,
                        tint = Ambar
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(alerta)
                }
            }
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Movimientos recientes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onVerTodo) { Text("Ver todo") }
            }
        }
        if (resumen.recientes.isEmpty()) {
            item { TextoVacio("Aún no tienes movimientos. Registra tu primer ingreso o gasto.") }
        }
        items(resumen.recientes, key = { it.id }) { movimiento ->
            MovimientoItem(movimiento = movimiento, onClick = { onMovimiento(movimiento.id) })
        }
    }
}

@Composable
private fun TarjetaTotal(titulo: String, monto: Long, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatoPesos(monto),
                color = color,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
