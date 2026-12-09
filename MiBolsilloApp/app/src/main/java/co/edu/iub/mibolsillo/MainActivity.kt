package co.edu.iub.mibolsillo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.navigation.AppNavigation
import co.edu.iub.mibolsillo.ui.theme.MiBolsilloTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sesion: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // El modo oscuro viene de la preferencia del usuario; sin sesión se sigue al sistema
            val oscuro = sesion.usuario?.modoOscuro ?: isSystemInDarkTheme()
            MiBolsilloTheme(darkTheme = oscuro) {
                AppNavigation()
            }
        }
    }
}
