package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.AvisoSms
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.ChipSms
import co.edu.iub.mibolsillo.ui.components.RojoSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.ui.components.colorDesdeHex
import co.edu.iub.mibolsillo.ui.components.fechaCorta
import co.edu.iub.mibolsillo.ui.components.formatoPesos
import co.edu.iub.mibolsillo.viewModel.RevisarGastoViewModel

// FlowRow (chips que saltan de renglón) todavía es experimental, por eso el @OptIn
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RevisarGastoScreen(detectadoId: Long, onVolver: () -> Unit, onGuardado: () -> Unit) {
    val viewModel: RevisarGastoViewModel = hiltViewModel()
    val state = viewModel.uiState
    val detectado = state.detectado

    LaunchedEffect(detectadoId) { viewModel.cargar(detectadoId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // deja libre la barra de gestos del teléfono
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BarraTituloSms(titulo = "Revisar gasto", onVolver = onVolver)

        if (state.cargando) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = VerdeSms)
            }
        } else if (detectado == null) {
            if (state.error != null) AvisoSms(texto = state.error, esError = true)
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF5F7F6),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "SMS recibido · ${detectado.banco} · ${fechaCorta(detectado.fecha)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "- " + formatoPesos(detectado.monto),
                        color = RojoSms,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    )
                }
            }

            OutlinedTextField(
                value = state.descripcion,
                onValueChange = { viewModel.cambiarDescripcion(it) },
                label = { Text("Descripción") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Categoría", fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.categorias.forEach { categoria ->
                    ChipSms(
                        texto = categoria.nombre,
                        seleccionado = state.categoriaId == categoria.id,
                        onClick = { viewModel.cambiarCategoria(categoria.id) },
                        colorPunto = colorDesdeHex(categoria.color)
                    )
                }
            }

            OutlinedTextField(
                value = state.fecha,
                onValueChange = { viewModel.cambiarFecha(it) },
                label = { Text("Fecha (dd/mm/aaaa hh:mm)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.guardarRegla,
                    onCheckedChange = { viewModel.cambiarGuardarRegla(it) },
                    colors = CheckboxDefaults.colors(checkedColor = VerdeSms)
                )
                Text("Usar siempre esta categoría para este comercio")
            }

            if (state.error != null) AvisoSms(texto = state.error, esError = true)

            Button(
                onClick = { viewModel.guardar(onGuardado) },
                enabled = !state.guardando,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RojoSms),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Guardar gasto")
                }
            }
            Box(modifier = Modifier.height(8.dp))
        }
    }
}
