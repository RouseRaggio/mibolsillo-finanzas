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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.viewModel.AuthViewModel

@Composable
fun RecuperarScreen(
    onVolver: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState

    Scaffold(topBar = { BarraSuperior("Recuperar contraseña", onVolver) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                "Escribe el correo con el que te registraste y te ayudaremos a recuperar tu cuenta.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CampoTexto(
                estado.correo, viewModel::cambiarCorreo, "Correo electrónico",
                error = estado.errorCorreo, teclado = KeyboardType.Email
            )
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            if (estado.mensaje != null) {
                Text(estado.mensaje, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = { viewModel.recuperar() },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text("Enviar instrucciones")
                }
            }
        }
    }
}
