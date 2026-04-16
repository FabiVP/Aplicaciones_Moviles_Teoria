package com.example.appmibancosem2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmibancosem2.data.model.DemoData
import com.example.appmibancosem2.navigation.Screen
import com.example.appmibancosem2.ui.theme.*

// ══════════════════════════════════════════════════════════════
// M2 — DASHBOARD  |  HU-04
// Layout: Column con scroll (equivalente a ConstraintLayout)
// Widgets: TarjetaCuenta x2, BotonAccesoRapido x4, FilaTransaccion
// Requisito tarea: "mínimo 2 TarjetaCuenta + 4 botones de acceso rápido"
// ══════════════════════════════════════════════════════════════
@Composable
fun DashboardScreen(
    onNavigateTo: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = { MiBancoTopBar(titulo = "Mi Banco") }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ── Saludo personalizado ─────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountCircle, null,
                    tint = NavyPrimary, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "Bienvenido, ${DemoData.cuenta.titular.split(" ").first()}",
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = NavyDark
                )
            }

            // ── TARJETA 1: Cuenta Corriente ──────────────────
            // Widget: TarjetaCuenta con degradado y número enmascarado
            TarjetaCuenta(cuenta = DemoData.cuenta)

            // ── TARJETA 2: Cuenta Ahorro ─────────────────────
            // Requisito tarea: mínimo 2 TarjetaCuenta en el Dashboard
            TarjetaCuenta(cuenta = DemoData.cuentaAhorroVista)

            // ── 4 Botones de acceso rápido ───────────────────
            // Widget: BotonAccesoRapido con Intent explícito a cada módulo
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Accesos rápidos",
                        fontWeight = FontWeight.SemiBold,
                        color      = NavyDark,
                        fontSize   = 15.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Botón 1: navega a M3 Transacciones
                        BotonAccesoRapido(
                            icono    = Icons.Default.Receipt,
                            etiqueta = "Movimientos",
                            color    = NavyPrimary,
                            onClick  = { onNavigateTo(Screen.Transacciones) }
                        )
                        // Botón 2: navega a M4 Pagos
                        BotonAccesoRapido(
                            icono    = Icons.Default.Payment,
                            etiqueta = "Pagar",
                            color    = GreenPositive,
                            onClick  = { onNavigateTo(Screen.Pagos) }
                        )
                        // Botón 3: navega a M5 Préstamos
                        BotonAccesoRapido(
                            icono    = Icons.Default.AccountBalance,
                            etiqueta = "Préstamos",
                            color    = GoldAccent,
                            onClick  = { onNavigateTo(Screen.Prestamos) }
                        )
                        // Botón 4: navega a M6 Ahorro
                        BotonAccesoRapido(
                            icono    = Icons.Default.Savings,
                            etiqueta = "Ahorro",
                            color    = NavyLight,
                            onClick  = { onNavigateTo(Screen.Ahorro) }
                        )
                    }
                }
            }

            // ── Últimos movimientos (preview de M3) ──────────
            // Widget: LazyColumn parcial — muestra solo los 3 más recientes
            Card(
                shape  = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Últimos movimientos",
                            fontWeight = FontWeight.SemiBold, color = NavyDark)
                        // Intent explícito a Transacciones para ver todos
                        TextButton(onClick = { onNavigateTo(Screen.Transacciones) }) {
                            Text("Ver todos", color = GoldAccent, fontSize = 12.sp)
                        }
                    }
                    // Solo los 3 más recientes en el Dashboard
                    DemoData.transacciones.take(3).forEach { tx ->
                        FilaTransaccion(transaccion = tx)
                    }
                }
            }

            // ── Botón de Logout ──────────────────────────────
            // Limpia todo el back stack con popUpTo(0)
            OutlinedButton(
                onClick  = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }
}