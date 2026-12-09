package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.GastoDetectado
import co.edu.iub.mibolsillo.ui.components.AvisoSms
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.ChipSms
import co.edu.iub.mibolsillo.ui.components.RojoSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.ui.components.fechaCorta
import co.edu.iub.mibolsillo.ui.components.formatoPesos
import co.edu.iub.mibolsillo.viewModel.DetectadosViewModel

@Composable
fun GastosDetectadosScreen(onVolver: () -> Unit, onRevisar: (Long) -> Unit) {
    val viewModel: DetectadosViewModel = hiltViewModel()
    val state = viewModel.uiState

    // Se recarga cada vez que se abre la pantalla (por ejemplo al volver de revisar un gasto)
    LaunchedEffect(Unit) { viewModel.cargar() }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        BarraTituloSms(titulo = "Gastos detectados", onVolver = onVolver)

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipSms(
                texto = "Por revisar (${state.cantidadPorRevisar})",
                seleccionado = state.estado == "POR_REVISAR",
                onClick = { viewModel.seleccionarEstado("POR_REVISAR") }
            )
            ChipSms(
                texto = "Registrados",
                seleccionado = state.estado == "REGISTRADO",
                onClick = { viewModel.seleccionarEstado("REGISTRADO") }
            )
            ChipSms(
                texto = "Ignorados",
                seleccionado = state.estado == "IGNORADO",
                onClick = { viewModel.seleccionarEstado("IGNORADO") }
            )
        }

        if (state.error != null) {
            AvisoSms(
                texto = state.error,
                esError = true,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)
            )
        }
        if (state.mensaje != null) {
            AvisoSms(
                texto = state.mensaje,
                esError = false,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            val lista = state.visibles
            when {
                state.cargando -> CircularProgressIndicator(
                    color = VerdeSms,
                    modifier = Modifier.align(Alignment.Center)
                )
                lista.isEmpty() -> Text(
                    text = "No hay gastos en esta lista",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lista, key = { it.id }) { gasto ->
                        TarjetaDetectado(
                            gasto = gasto,
                            habilitado = !state.procesando,
                            onConfirmar = { viewModel.confirmar(gasto) },
                            onEditar = { onRevisar(gasto.id) },
                            onIgnorar = { viewModel.ignorar(gasto) }
                        )
                    }
                }
            }
        }

        if (state.estado == "POR_REVISAR" && state.cantidadPorRevisar > 0) {
            Button(
                onClick = { viewModel.confirmarTodos() },
                enabled = !state.procesando,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VerdeSms),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp)
            ) {
                Text("Confirmar todos (${state.cantidadPorRevisar})")
            }
        }
    }
}

@Composable
private fun TarjetaDetectado(
    gasto: GastoDetectado,
    habilitado: Boolean,
    onConfirmar: () -> Unit,
    onEditar: () -> Unit,
    onIgnorar: () -> Unit
) {
    val porRevisar = gasto.estado == "POR_REVISAR"
    val categoria = gasto.categoriaNombre ?: "Sin categoría"
    val detalle = (if (porRevisar) "Sugerido: " else "") + categoria + " · " + fechaCorta(gasto.fecha)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF5F7F6),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gasto.comercio, fontWeight = FontWeight.Bold)
                    Text(detalle, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "- " + formatoPesos(gasto.monto),
                    color = RojoSms,
                    fontWeight = FontWeight.Bold
                )
            }
            if (porRevisar) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConfirmar,
                        enabled = habilitado,
                        colors = ButtonDefaults.buttonColors(containerColor = VerdeSms),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sms_check),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("  Confirmar")
                    }
                    OutlinedButton(
                        onClick = onEditar,
                        enabled = habilitado,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Editar", color = VerdeSms)
                    }
                    Box(modifier = Modifier.weight(1f))
                    IconButton(onClick = onIgnorar, enabled = habilitado) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sms_cerrar),
                            contentDescription = "Ignorar",
                            tint = RojoSms
                        )
                    }
                }
            }
        }
    }
}
