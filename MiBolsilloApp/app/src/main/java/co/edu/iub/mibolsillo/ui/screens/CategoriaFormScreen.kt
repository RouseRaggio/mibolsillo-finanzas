package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.colorDesdeHex
import co.edu.iub.mibolsillo.ui.state.COLORES_CATEGORIA
import co.edu.iub.mibolsillo.viewModel.CategoriaFormViewModel

@Composable
fun CategoriaFormScreen(
    tipo: TipoMovimiento,
    id: Long?,
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: CategoriaFormViewModel = hiltViewModel()
) {
    LaunchedEffect(tipo, id) { viewModel.iniciar(tipo, id) }
    val estado = viewModel.uiState

    Scaffold(
        topBar = { BarraSuperior(if (estado.editando) "Editar categoría" else "Nueva categoría", onVolver) }
    ) { padding ->
        if (estado.cargando) {
            Cargando(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            CampoTexto(estado.nombre, viewModel::cambiarNombre, "Nombre", error = estado.errorNombre)
            Text("Tipo", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = estado.tipo == TipoMovimiento.INGRESO,
                    onClick = { viewModel.cambiarTipo(TipoMovimiento.INGRESO) },
                    label = { Text("Ingreso") }
                )
                FilterChip(
                    selected = estado.tipo == TipoMovimiento.GASTO,
                    onClick = { viewModel.cambiarTipo(TipoMovimiento.GASTO) },
                    label = { Text("Gasto") }
                )
            }
            CampoTexto(estado.descripcion, viewModel::cambiarDescripcion, "Descripción (opcional)")
            Text("Color", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                COLORES_CATEGORIA.forEach { hex ->
                    val elegido = hex == estado.color
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorDesdeHex(hex))
                            .border(
                                border = if (elegido) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
                                else BorderStroke(0.dp, colorDesdeHex(hex)),
                                shape = CircleShape
                            )
                            .clickable { viewModel.cambiarColor(hex) }
                    )
                }
            }
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { viewModel.guardar(onGuardado) },
                enabled = !estado.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar categoría")
                }
            }
        }
    }
}
