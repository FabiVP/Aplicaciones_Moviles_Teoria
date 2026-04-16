package com.example.appmibancosem2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmibancosem2.data.model.Cuenta
import com.example.appmibancosem2.data.model.Transaccion
import com.example.appmibancosem2.ui.theme.*

// ══════════════════════════════════════════════════════════════
// COMPONENTES REUTILIZABLES — Portal Financiero Mi Banco
// Requisito rúbrica: "TopBar unificado en todos los módulos"
// ══════════════════════════════════════════════════════════════

// ── TopBar corporativo — aparece en TODOS los módulos ────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiBancoTopBar(
    titulo: String,
    mostrarBack: Boolean = false,
    onBack: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(text = titulo, color = Color.White, fontWeight = FontWeight.Bold)
        },
        navigationIcon = {
            // Botón "Regresar" presente en todos los módulos secundarios
            if (mostrarBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Regresar", tint = Color.White)
                }
            }
        },
        // Color NavyPrimary consistente en toda la app
        colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
    )
}

// ── Tarjeta de cuenta (usada en M2 Dashboard) ────────────────
// Widget: Card con degradado + número enmascarado + saldo formateado
// Requisito tarea M2: "mínimo 2 TarjetaCuenta"
@Composable
fun TarjetaCuenta(cuenta: Cuenta, modifier: Modifier = Modifier) {
    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        // Box con degradado horizontal corporativo NavyPrimary → NavyLight
        Box(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(NavyPrimary, NavyLight)))
                .padding(24.dp)
        ) {
            Column {
                // Fila superior: badge de tipo + ícono CreditCard
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Badge con tipo de cuenta (Corriente / Ahorro)
                    Surface(
                        color = GoldAccent.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text     = cuenta.tipo,
                            color    = GoldLight,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    // Ícono en esquina superior derecha
                    Icon(Icons.Default.CreditCard, null, tint = GoldLight,
                        modifier = Modifier.size(24.dp))
                }

                Spacer(Modifier.height(12.dp))

                // Número enmascarado: ****xxxx (solo últimos 4 dígitos)
                Text(
                    text          = "****${cuenta.numero.takeLast(4)}",
                    color         = Color.White.copy(alpha = 0.7f),
                    fontSize      = 14.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(6.dp))

                // Etiqueta y saldo formateado S/ x,xxx.xx
                Text("Saldo disponible", color = Color.White.copy(0.7f), fontSize = 12.sp)
                Text(
                    text       = "S/ %,.2f".format(cuenta.saldo),
                    color      = Color.White,
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))

                // Titular de la cuenta
                Text(cuenta.titular, color = GoldLight, fontSize = 13.sp)
            }
        }
    }
}

// ── Botón de acceso rápido (usado en M2 Dashboard) ───────────
// Widget: FilledIconButton + texto debajo
@Composable
fun BotonAccesoRapido(
    icono: ImageVector,
    etiqueta: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick  = onClick,
            modifier = Modifier.size(56.dp),
            colors   = IconButtonDefaults.filledIconButtonColors(
                containerColor = color.copy(alpha = 0.15f)
            )
        ) {
            Icon(icono, etiqueta, tint = color, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(etiqueta, fontSize = 12.sp, color = NavyDark, fontWeight = FontWeight.Medium)
    }
}

// ── Fila de transacción (usada en M3 Transacciones) ──────────
// Widget: Row horizontal con barra de color + descripción + monto
@Composable
fun FilaTransaccion(transaccion: Transaccion) {
    Row(
        modifier          = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Barra lateral de color: rojo = débito, verde = crédito
        Box(
            modifier = Modifier
                .size(10.dp, 40.dp)
                .background(
                    color = if (transaccion.esDebito()) RedNegative else GreenPositive,
                    shape = RoundedCornerShape(4.dp)
                )
        )
        Spacer(Modifier.width(12.dp))

        // Descripción y fecha
        Column(modifier = Modifier.weight(1f)) {
            Text(transaccion.descripcion, fontWeight = FontWeight.Medium,
                fontSize = 14.sp, color = NavyDark)
            Text(transaccion.fecha, fontSize = 12.sp, color = GrayMedium)
        }

        // Monto con prefijo +/− y color según tipo
        Text(
            text       = (if (transaccion.esDebito()) "−" else "+") + transaccion.montoFormateado(),
            color      = if (transaccion.esDebito()) RedNegative else GreenPositive,
            fontWeight = FontWeight.Bold,
            fontSize   = 14.sp
        )
    }
    HorizontalDivider(color = Color(0xFFEEEEEE))
}