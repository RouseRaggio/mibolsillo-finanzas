package co.edu.iub.mibolsillo.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.ui.screens.ActivarSmsScreen
import co.edu.iub.mibolsillo.ui.screens.AsistenteScreen
import co.edu.iub.mibolsillo.ui.screens.BienvenidaScreen
import co.edu.iub.mibolsillo.ui.screens.CambiarContrasenaScreen
import co.edu.iub.mibolsillo.ui.screens.CategoriaFormScreen
import co.edu.iub.mibolsillo.ui.screens.CategoriasScreen
import co.edu.iub.mibolsillo.ui.screens.ConfigSmsScreen
import co.edu.iub.mibolsillo.ui.screens.RemitentesScreen
import co.edu.iub.mibolsillo.ui.screens.EditarPerfilScreen
import co.edu.iub.mibolsillo.ui.screens.GastosDetectadosScreen
import co.edu.iub.mibolsillo.ui.screens.InicioScreen
import co.edu.iub.mibolsillo.ui.screens.LoginScreen
import co.edu.iub.mibolsillo.ui.screens.MovimientoDetalleScreen
import co.edu.iub.mibolsillo.ui.screens.MovimientoFormScreen
import co.edu.iub.mibolsillo.ui.screens.MovimientosScreen
import co.edu.iub.mibolsillo.ui.screens.PerfilScreen
import co.edu.iub.mibolsillo.ui.screens.RecuperarScreen
import co.edu.iub.mibolsillo.ui.screens.RegistroScreen
import co.edu.iub.mibolsillo.ui.screens.ReportesScreen
import co.edu.iub.mibolsillo.ui.screens.RevisarGastoScreen

// Rutas de la app
object Rutas {
    const val BIENVENIDA = "bienvenida"
    const val REGISTRO = "registro"
    const val LOGIN = "login"
    const val RECUPERAR = "recuperar"

    // Pestañas de la barra inferior
    const val INICIO = "inicio"
    const val MOVIMIENTOS = "movimientos"
    const val ASISTENTE = "asistente"
    const val REPORTES = "reportes"
    const val PERFIL = "perfil"

    // Formulario de movimiento: tipo obligatorio e id opcional (para editar)
    const val MOVIMIENTO_FORM = "movimiento_form/{tipo}?id={id}"
    const val MOVIMIENTO_DETALLE = "movimiento/{id}"
    const val CATEGORIAS = "categorias"
    const val CATEGORIA_FORM = "categoria_form/{tipo}?id={id}"
    const val PERFIL_EDITAR = "perfil_editar"
    const val PERFIL_CONTRASENA = "perfil_contrasena"

    const val SMS_ACTIVAR = "sms_activar"
    const val SMS_CONFIG = "sms_config"
    const val SMS_DETECTADOS = "sms_detectados"
    const val SMS_REMITENTES = "sms_remitentes"
    const val SMS_REVISAR = "sms_revisar/{detectadoId}"

    fun movimientoForm(tipo: TipoMovimiento, id: Long? = null) =
        "movimiento_form/${tipo.name}" + if (id != null) "?id=$id" else ""

    fun movimientoDetalle(id: Long) = "movimiento/$id"

    fun categoriaForm(tipo: TipoMovimiento, id: Long? = null) =
        "categoria_form/${tipo.name}" + if (id != null) "?id=$id" else ""

    fun smsRevisar(id: Long) = "sms_revisar/$id"
}

private class Pestana(val ruta: String, val titulo: String, val icono: Int)

private val pestanas = listOf(
    Pestana(Rutas.INICIO, "Inicio", R.drawable.ic_inicio),
    Pestana(Rutas.MOVIMIENTOS, "Movimientos", R.drawable.ic_movimientos),
    Pestana(Rutas.ASISTENTE, "Asistente", R.drawable.ic_asistente),
    Pestana(Rutas.REPORTES, "Reportes", R.drawable.ic_reportes),
    Pestana(Rutas.PERFIL, "Perfil", R.drawable.ic_perfil)
)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val mostrarBarra = pestanas.any { it.ruta == rutaActual }

    Scaffold(
        // Cada pantalla maneja sus propios márgenes del sistema; aquí solo se reserva la barra inferior
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    pestanas.forEach { pestana ->
                        NavigationBarItem(
                            selected = rutaActual == pestana.ruta,
                            onClick = { navController.irAPestana(pestana.ruta) },
                            icon = { Icon(painterResource(pestana.icono), contentDescription = null) },
                            label = { Text(pestana.titulo) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        val inferior = PaddingValues(bottom = padding.calculateBottomPadding())
        NavHost(
            navController = navController,
            startDestination = Rutas.BIENVENIDA,
            modifier = Modifier
                .padding(inferior)
                .consumeWindowInsets(inferior)
        ) {
            // ---- Módulo 1: autenticación
            composable(Rutas.BIENVENIDA) {
                BienvenidaScreen(
                    onCrearCuenta = { navController.navigate(Rutas.REGISTRO) },
                    onIniciarSesion = { navController.navigate(Rutas.LOGIN) }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onVolver = { navController.popBackStack() },
                    onRegistrado = { navController.irAInicioLimpiando() }
                )
            }
            composable(Rutas.LOGIN) {
                LoginScreen(
                    onVolver = { navController.popBackStack() },
                    onIngresado = { navController.irAInicioLimpiando() },
                    onRecuperar = { navController.navigate(Rutas.RECUPERAR) },
                    onRegistro = { navController.navigate(Rutas.REGISTRO) }
                )
            }
            composable(Rutas.RECUPERAR) {
                RecuperarScreen(onVolver = { navController.popBackStack() })
            }

            // ---- Pestañas
            composable(Rutas.INICIO) {
                InicioScreen(
                    onNuevoMovimiento = { navController.navigate(Rutas.movimientoForm(it)) },
                    onVerTodo = { navController.irAPestana(Rutas.MOVIMIENTOS) },
                    onDetectados = { navController.navigate(Rutas.SMS_DETECTADOS) },
                    onAsistente = { navController.irAPestana(Rutas.ASISTENTE) },
                    onMovimiento = { navController.navigate(Rutas.movimientoDetalle(it)) }
                )
            }
            composable(Rutas.MOVIMIENTOS) {
                MovimientosScreen(
                    onCategorias = { navController.navigate(Rutas.CATEGORIAS) },
                    onNuevoGasto = { navController.navigate(Rutas.movimientoForm(TipoMovimiento.GASTO)) },
                    onMovimiento = { navController.navigate(Rutas.movimientoDetalle(it)) }
                )
            }
            composable(Rutas.ASISTENTE) {
                AsistenteScreen(onVolver = { navController.irAPestana(Rutas.INICIO) })
            }
            composable(Rutas.REPORTES) {
                ReportesScreen()
            }
            composable(Rutas.PERFIL) {
                PerfilScreen(
                    onEditar = { navController.navigate(Rutas.PERFIL_EDITAR) },
                    onContrasena = { navController.navigate(Rutas.PERFIL_CONTRASENA) },
                    onCategorias = { navController.navigate(Rutas.CATEGORIAS) },
                    onSms = { navController.navigate(Rutas.SMS_ACTIVAR) },
                    onSesionCerrada = {
                        navController.navigate(Rutas.BIENVENIDA) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }

            // ---- Módulos 3 y 4: formulario de ingreso/gasto y detalle
            composable(
                route = Rutas.MOVIMIENTO_FORM,
                arguments = listOf(
                    navArgument("tipo") { type = NavType.StringType },
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val tipo = TipoMovimiento.valueOf(backStackEntry.arguments?.getString("tipo") ?: "GASTO")
                val id = backStackEntry.arguments?.getLong("id") ?: -1L
                MovimientoFormScreen(
                    tipo = tipo,
                    id = if (id == -1L) null else id,
                    onVolver = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }
            composable(
                route = Rutas.MOVIMIENTO_DETALLE,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                MovimientoDetalleScreen(
                    id = id,
                    onVolver = { navController.popBackStack() },
                    onEditar = { tipo, movimientoId ->
                        navController.navigate(Rutas.movimientoForm(tipo, movimientoId))
                    },
                    onEliminado = { navController.popBackStack() }
                )
            }

            // ---- Módulo 5: categorías
            composable(Rutas.CATEGORIAS) {
                CategoriasScreen(
                    onVolver = { navController.popBackStack() },
                    onNueva = { navController.navigate(Rutas.categoriaForm(it)) },
                    onEditar = { tipo, id -> navController.navigate(Rutas.categoriaForm(tipo, id)) }
                )
            }
            composable(
                route = Rutas.CATEGORIA_FORM,
                arguments = listOf(
                    navArgument("tipo") { type = NavType.StringType },
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L }
                )
            ) { backStackEntry ->
                val tipo = TipoMovimiento.valueOf(backStackEntry.arguments?.getString("tipo") ?: "GASTO")
                val id = backStackEntry.arguments?.getLong("id") ?: -1L
                CategoriaFormScreen(
                    tipo = tipo,
                    id = if (id == -1L) null else id,
                    onVolver = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }

            // ---- Módulo 7: perfil
            composable(Rutas.PERFIL_EDITAR) {
                EditarPerfilScreen(onVolver = { navController.popBackStack() })
            }
            composable(Rutas.PERFIL_CONTRASENA) {
                CambiarContrasenaScreen(onVolver = { navController.popBackStack() })
            }

            // ---- Módulo 8: lectura de SMS (pantallas de otro módulo)
            composable(Rutas.SMS_ACTIVAR) {
                ActivarSmsScreen(
                    onVolver = { navController.popBackStack() },
                    onActivado = {
                        navController.navigate(Rutas.SMS_CONFIG) {
                            popUpTo(Rutas.SMS_ACTIVAR) { inclusive = true }
                        }
                    }
                )
            }
            composable(Rutas.SMS_CONFIG) {
                ConfigSmsScreen(
                    onVolver = { navController.popBackStack() },
                    onVerDetectados = { navController.navigate(Rutas.SMS_DETECTADOS) },
                    onRemitentes = { navController.navigate(Rutas.SMS_REMITENTES) }
                )
            }
            composable(Rutas.SMS_REMITENTES) {
                RemitentesScreen(onVolver = { navController.popBackStack() })
            }
            composable(Rutas.SMS_DETECTADOS) {
                GastosDetectadosScreen(
                    onVolver = { navController.popBackStack() },
                    onRevisar = { navController.navigate(Rutas.smsRevisar(it)) }
                )
            }
            composable(
                route = Rutas.SMS_REVISAR,
                arguments = listOf(navArgument("detectadoId") { type = NavType.LongType })
            ) { backStackEntry ->
                RevisarGastoScreen(
                    detectadoId = backStackEntry.arguments?.getLong("detectadoId") ?: 0L,
                    onVolver = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }
        }
    }
}

// Cambia de pestaña guardando el estado de la anterior y sin apilar pantallas repetidas
private fun NavHostController.irAPestana(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Después de iniciar sesión o registrarse: va a Inicio y borra la pila (ya no se vuelve al login)
private fun NavHostController.irAInicioLimpiando() {
    navigate(Rutas.INICIO) {
        popUpTo(graph.id) { inclusive = true }
    }
}
