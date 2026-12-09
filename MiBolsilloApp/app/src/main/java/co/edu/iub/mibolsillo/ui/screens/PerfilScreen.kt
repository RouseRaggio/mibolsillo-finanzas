package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.iniciales
import co.edu.iub.mibolsillo.viewModel.PerfilViewModel

@Composable
fun PerfilScreen(
    onEditar: () -> Unit,
    onContrasena: () -> Unit,
    onCategorias: () -> Unit,
    onSms: () -> Unit,
    onSesionCerrada: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val usuario = viewModel.usuario
    val estado = viewModel.uiState

    Scaffold(topBar = { BarraSuperior("Perfil") }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = iniciales(usuario?.nombre ?: ""),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(usuario?.correo ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    FilaOpcion(R.drawable.ic_persona, "Editar información personal", onEditar)
                    FilaOpcion(R.drawable.ic_candado, "Cambiar contraseña", onContrasena)
                    FilaOpcion(R.drawable.ic_categorias, "Categorías", onCategorias)
                    FilaOpcion(R.drawable.ic_sms, "Lectura de SMS", onSms)
                }
            }

            Text(
                "Configuración",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // La moneda es solo informativa
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_moneda), contentDescription = null)
                        Spacer(Modifier.width(16.dp))
                        Text("Moneda", modifier = Modifier.weight(1f))
                        Text("Peso colombiano", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilaSwitch(
                        icono = R.drawable.ic_notificaciones,
                        titulo = "Notificaciones",
                        activo = usuario?.notificaciones ?: false,
                        onCambio = viewModel::cambiarNotificaciones
                    )
                    FilaSwitch(
                        icono = R.drawable.ic_modo_oscuro,
                        titulo = "Modo oscuro",
                        activo = usuario?.modoOscuro ?: false,
                        onCambio = viewModel::cambiarModoOscuro
                    )
                }
            }
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.cerrarSesion(onSesionCerrada) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(painterResource(R.drawable.ic_salir), contentDescription = null, modifier = Modifier.size(18.dp))
                Text("  Cerrar sesión")
            }
        }
    }
}

@Composable
private fun FilaOpcion(icono: Int, titulo: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Icon(painterResource(icono), contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Text(titulo, modifier = Modifier.weight(1f))
        Icon(
            painterResource(R.drawable.ic_siguiente),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FilaSwitch(icono: Int, titulo: String, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(painterResource(icono), contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Text(titulo, modifier = Modifier.weight(1f))
        Switch(checked = activo, onCheckedChange = onCambio)
    }
}
