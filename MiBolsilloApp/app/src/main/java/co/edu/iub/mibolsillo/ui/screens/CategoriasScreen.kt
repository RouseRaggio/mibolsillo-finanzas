package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import co.edu.iub.mibolsillo.domain.model.Categoria
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.components.AlMostrarse
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.Cargando
import co.edu.iub.mibolsillo.ui.components.CirculoColor
import co.edu.iub.mibolsillo.ui.components.ErrorConReintento
import co.edu.iub.mibolsillo.ui.components.TextoVacio
import co.edu.iub.mibolsillo.viewModel.CategoriasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(
    onVolver: () -> Unit,
    onNueva: (TipoMovimiento) -> Unit,
    onEditar: (TipoMovimiento, Long) -> Unit,
    viewModel: CategoriasViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Categoria?>(null) }

    AlMostrarse { viewModel.cargar() }

    LaunchedEffect(estado.mensaje) {
        if (estado.mensaje != null) {
            snackbar.showSnackbar(estado.mensaje)
            viewModel.mensajeMostrado()
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Categorías", onVolver) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNueva(estado.tipo) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(painterResource(R.drawable.ic_agregar), contentDescription = "Nueva categoría")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = if (estado.tipo == TipoMovimiento.INGRESO) 0 else 1) {
                Tab(
                    selected = estado.tipo == TipoMovimiento.INGRESO,
                    onClick = { viewModel.cambiarTipo(TipoMovimiento.INGRESO) },
                    text = { Text("Ingresos") }
                )
                Tab(
                    selected = estado.tipo == TipoMovimiento.GASTO,
                    onClick = { viewModel.cambiarTipo(TipoMovimiento.GASTO) },
                    text = { Text("Gastos") }
                )
            }
            val visibles = viewModel.visibles()
            when {
                estado.cargando -> Cargando()
                estado.error != null && estado.categorias.isEmpty() ->
                    ErrorConReintento(estado.error, viewModel::cargar)
                visibles.isEmpty() -> TextoVacio("No hay categorías de este tipo")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visibles, key = { it.id }) { categoria ->
                        FilaCategoria(
                            categoria = categoria,
                            onEditar = { onEditar(categoria.tipo, categoria.id) },
                            onEliminar = { porEliminar = categoria }
                        )
                    }
                }
            }
        }
    }

    val categoria = porEliminar
    if (categoria != null) {
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar categoría") },
            text = { Text("¿Seguro que quieres eliminar la categoría \"${categoria.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    porEliminar = null
                    viewModel.eliminar(categoria)
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaCategoria(categoria: Categoria, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
        ) {
            CirculoColor(hex = categoria.color)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(categoria.nombre, fontWeight = FontWeight.Medium)
                Text(
                    text = if (categoria.movimientos == 1) "1 movimiento" else "${categoria.movimientos} movimientos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEditar) {
                Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar")
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    painterResource(R.drawable.ic_eliminar),
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
