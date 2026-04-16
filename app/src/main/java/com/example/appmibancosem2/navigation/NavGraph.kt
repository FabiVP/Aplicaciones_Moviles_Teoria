package com.example.appmibancosem2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.appmibancosem2.ui.screens.*

// ══════════════════════════════════════════════════════════════
// GRAFO DE NAVEGACIÓN — Portal Financiero Mi Banco
// Configura todas las rutas del portal: Login → Dashboard → M3..M6
// Requisito rúbrica: "NavGraph configurado con todas las rutas"
// ══════════════════════════════════════════════════════════════
@Composable
fun MiBancoNavGraph(navController: NavHostController) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Login.route
    ) {

        // ── M1: Login ────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    // Navega al Dashboard y elimina Login del back stack
                    // Equivalente: startActivity(intent); finish()
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ── M2: Dashboard ────────────────────────────────────
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateTo = { screen ->
                    // Intent explícito Dashboard → módulo seleccionado
                    navController.navigate(screen.route)
                },
                onLogout = {
                    // Logout limpia todo el back stack (popUpTo(0))
                    // Equivalente: finishAffinity() + startActivity(Login)
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── M3: Transacciones ────────────────────────────────
        // Botón "Regresar" → popBackStack() en todos los módulos
        composable(Screen.Transacciones.route) {
            TransaccionesScreen(onBack = { navController.popBackStack() })
        }

        // ── M4: Pagos ────────────────────────────────────────
        composable(Screen.Pagos.route) {
            PagosScreen(
                onBack = { navController.popBackStack() },
                // BONUS: pasa datos del formulario a la pantalla de confirmación
                onConfirmar = { servicio, monto, contrato ->
                    navController.navigate(
                        Screen.ConfirmacionPago.crearRuta(servicio, monto, contrato)
                    )
                }
            )
        }

        // ── M4 BONUS: Confirmación de Pago ───────────────────
        // Recibe los datos pasados desde PagosScreen como extras de ruta
        // Equivalente: val servicio = intent.getStringExtra("servicio")
        composable(
            route     = Screen.ConfirmacionPago.route,
            arguments = listOf(
                navArgument("servicio") { type = NavType.StringType },
                navArgument("monto")    { type = NavType.StringType },
                navArgument("contrato") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val servicio = backStackEntry.arguments?.getString("servicio") ?: ""
            val monto    = backStackEntry.arguments?.getString("monto")    ?: ""
            val contrato = backStackEntry.arguments?.getString("contrato") ?: ""

            ConfirmacionPagoScreen(
                servicio  = servicio,
                monto     = monto,
                contrato  = contrato,
                onBack    = { navController.popBackStack() },
                onVolver  = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = false }
                    }
                }
            )
        }

        // ── M5: Préstamos ────────────────────────────────────
        composable(Screen.Prestamos.route) {
            PrestamosScreen(onBack = { navController.popBackStack() })
        }

        // ── M6: Ahorro ───────────────────────────────────────
        composable(Screen.Ahorro.route) {
            AhorroScreen(onBack = { navController.popBackStack() })
        }
    }
}