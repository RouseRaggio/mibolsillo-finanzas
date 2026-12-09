package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.viewModel.PerfilViewModel

@Composable
fun CambiarContrasenaScreen(
    onVolver: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.iniciarCambioContrasena() }
    val estado = viewModel.uiState

    Scaffold(topBar = { BarraSuperior("Cambiar contraseña", onVolver) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            CampoTexto(
                estado.actual, viewModel::cambiarActual, "Contraseña actual",
                error = estado.errorActual, esContrasena = true
            )
            CampoTexto(
                estado.nueva, viewModel::cambiarNueva, "Nueva contraseña",
                error = estado.errorNueva, esContrasena = true
            )
            CampoTexto(
                estado.confirmar, viewModel::cambiarConfirmar, "Confirmar nueva contraseña",
                error = estado.errorConfirmar, esContrasena = true
            )
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            if (estado.mensaje != null) {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = { viewModel.guardarContrasena() },
                enabled = !estado.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text("Cambiar contraseña")
                }
            }
        }
    }
}
