package co.edu.iub.mibolsillo.ui.components

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

// Ejecuta la acción cada vez que la pantalla queda visible (al abrirla y al volver a ella)
@Composable
fun AlMostrarse(accion: () -> Unit) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        accion()
    }
}
