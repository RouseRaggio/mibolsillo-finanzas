package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.domain.model.Reporte
import co.edu.iub.mibolsillo.ui.components.AlMostrarse
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.CirculoColor
import co.edu.iub.mibolsillo.ui.components.ErrorConReintento
import co.edu.iub.mibolsillo.ui.components.TextoVacio
import co.edu.iub.mibolsillo.ui.components.colorDesdeHex
import co.edu.iub.mibolsillo.ui.components.formatoPesos
import co.edu.iub.mibolsillo.viewModel.ReportesViewModel
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(viewModel: ReportesViewModel = hiltViewModel()) {
    val estado = viewModel.uiState
    val periodos = listOf("SEMANA" to "Semana", "MES" to "Mes", "ANIO" to "Año")

    AlMostrarse { viewModel.cargar() }

    Scaffold(topBar = { BarraSuperior("Reportes") }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                periodos.forEachIndexed { indice, (clave, titulo) ->
                    SegmentedButton(
                        selected = estado.periodo == clave,
                        onClick = { viewModel.cambiarPeriodo(clave) },
                        shape = SegmentedButtonDefaults.itemShape(indice, periodos.size)
                    ) { Text(titulo) }
                }
            }
            val reporte = estado.reporte
            when {
                reporte != null -> {
                    if (estado.error != null) {
                        Text(estado.error, color = MaterialTheme.colorScheme.error)
                    }
                    ContenidoReporte(reporte)
                }
                estado.cargando -> Box(Modifier.fillMaxWidth().height(200.dp)) { Cargando() }
                else -> Box(Modifier.fillMaxWidth().height(240.dp)) {
                    ErrorConReintento(estado.error ?: "No se pudo cargar el reporte", viewModel::cargar)
                }
            }
        }
    }
}

@Composable
private fun ContenidoReporte(reporte: Reporte) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TarjetaResumen("Ingresos", reporte.ingresos, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        TarjetaResumen("Gastos", reporte.gastos, MaterialTheme.colorScheme.error, Modifier.weight(1f))
        TarjetaResumen(
            "Saldo", reporte.saldo,
            if (reporte.saldo >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            Modifier.weight(1f)
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Ingresos vs gastos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            GraficoBarras(reporte)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Gastos por categoría", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (reporte.porCategoria.isEmpty()) {
                TextoVacio("No hay gastos en este periodo")
            }
            reporte.porCategoria.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CirculoColor(hex = item.color, tamano = 12.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(item.categoria, modifier = Modifier.weight(1f))
                        Text(
                            text = formatoPesos(item.total) + "  " + item.porcentaje.roundToInt() + "%",
                            fontWeight = FontWeight.Medium
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (item.porcentaje / 100.0).toFloat().coerceIn(0f, 1f) },
                        color = colorDesdeHex(item.color),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaResumen(titulo: String, monto: Long, color: Color, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = formatoPesos(monto),
                color = color,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Gráfico de barras hecho solo con Box: la altura de cada barra es proporcional al valor más alto
@Composable
private fun GraficoBarras(reporte: Reporte) {
    val maximo = max(1L, reporte.barras.maxOfOrNull { max(it.ingresos, it.gastos) } ?: 1L)
    val alturaMaxima = 140f

    fun altura(valor: Long): Float = if (valor <= 0) 2f else max(2f, alturaMaxima * valor / maximo)

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        reporte.barras.forEach { barra ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.height(alturaMaxima.dp)
                ) {
                    Box(
                        Modifier
                            .width(18.dp)
                            .height(altura(barra.ingresos).dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Box(
                        Modifier
                            .width(18.dp)
                            .height(altura(barra.gastos).dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(MaterialTheme.colorScheme.error)
                    )
                }
                Text(barra.etiqueta, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Leyenda("Ingresos", MaterialTheme.colorScheme.primary)
        Leyenda("Gastos", MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun Leyenda(texto: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall)
    }
}
