package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.AlMostrarse
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.ErrorConReintento
import co.edu.iub.mibolsillo.ui.components.MovimientoItem
import co.edu.iub.mibolsillo.ui.components.TextoVacio
import co.edu.iub.mibolsillo.ui.components.etiquetaDia
import co.edu.iub.mibolsillo.ui.components.mesAbreviado
import co.edu.iub.mibolsillo.viewModel.MovimientosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientosScreen(
    onCategorias: () -> Unit,
    onNuevoGasto: () -> Unit,
    onMovimiento: (Long) -> Unit,
    viewModel: MovimientosViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState
    val pestanas = listOf("Todos" to null, "Ingresos" to TipoMovimiento.INGRESO, "Gastos" to TipoMovimiento.GASTO)

    AlMostrarse { viewModel.cargar() }

    Scaffold(
        topBar = {
            BarraSuperior("Movimientos") {
                IconButton(onClick = onCategorias) {
                    Icon(painterResource(R.drawable.ic_categorias), contentDescription = "Categorías")
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNuevoGasto,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Nuevo gasto")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = pestanas.indexOfFirst { it.second == estado.tipo }) {
                pestanas.forEach { (titulo, tipo) ->
                    Tab(
                        selected = estado.tipo == tipo,
                        onClick = { viewModel.cambiarTipo(tipo) },
                        text = { Text(titulo) }
                    )
                }
            }
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::cambiarBusqueda,
                placeholder = { Text("Buscar movimientos") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_buscar), contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            // Selector simple de mes: ‹ Dic 2026 ›
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = viewModel::mesAnterior) {
                    Icon(painterResource(R.drawable.ic_izquierda), contentDescription = "Mes anterior")
                }
                Text(
                    text = mesAbreviado(estado.mes.monthValue) + " " + estado.mes.year,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = viewModel::mesSiguiente) {
                    Icon(painterResource(R.drawable.ic_derecha), contentDescription = "Mes siguiente")
                }
            }

            val visibles = viewModel.visibles()
            when {
                estado.cargando && estado.movimientos.isEmpty() -> Cargando()
                estado.error != null -> ErrorConReintento(estado.error, viewModel::cargar)
                visibles.isEmpty() -> TextoVacio("No hay movimientos para mostrar")
                else -> {
                    // Agrupados por día (la lista ya viene ordenada de más reciente a más antigua)
                    val grupos = visibles.groupBy { it.fecha.take(10) }
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        grupos.forEach { (dia, movimientos) ->
                            item(key = "dia-$dia") {
                                Text(
                                    text = etiquetaDia(dia),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                                )
                            }
                            items(movimientos, key = { it.id }) { movimiento ->
                                MovimientoItem(movimiento, onClick = { onMovimiento(movimiento.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
