package com.example.appmibancosem2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmibancosem2.data.model.*
import com.example.appmibancosem2.ui.theme.*
import java.util.Calendar

// ══════════════════════════════════════════════════════════════
// M3 — TRANSACCIONES  |  HU-06
// Layout: LazyColumn (equivalente a RecyclerView + LinearLayoutManager)
// Widgets: FilaTransaccion con colores dinámicos débito/crédito
// Requisito tarea: "mínimo 8 movimientos + filtro por tipo funcional"
// ══════════════════════════════════════════════════════════════
@Composable
fun TransaccionesScreen(onBack: () -> Unit) {
    // Estado del filtro: "Todos", "Débitos" o "Créditos"
    var filtro by remember { mutableStateOf("Todos") }

    // Filtrado en tiempo real según el estado del chip seleccionado
    val transaccionesFiltradas = when (filtro) {
        "Débitos"  -> DemoData.transacciones.filter { it.esDebito() }
        "Créditos" -> DemoData.transacciones.filter { !it.esDebito() }
        else       -> DemoData.transacciones
    }

    Scaffold(
        topBar = { MiBancoTopBar("Movimientos", mostrarBack = true, onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier       = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            // ── Tarjeta de resumen ───────────────────────────
            item {
                TarjetaCuenta(cuenta = DemoData.cuenta)
                Spacer(Modifier.height(16.dp))

                // Contador: X débitos | Y créditos
                val debitos  = DemoData.transacciones.count { it.esDebito() }
                val creditos = DemoData.transacciones.count { !it.esDebito() }
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Surface(
                        color = RedNegative.copy(0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "$debitos débitos",
                            color    = RedNegative,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = GreenPositive.copy(0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "$creditos créditos",
                            color    = GreenPositive,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Chips de filtro (Todos / Débitos / Créditos) ─
                // Widget: FilterChip — cambia el filtro en tiempo real
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Todos", "Débitos", "Créditos").forEach { opcion ->
                        FilterChip(
                            selected = filtro == opcion,
                            onClick  = { filtro = opcion },
                            label    = { Text(opcion, fontSize = 12.sp) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor     = Color.White
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Historial de Movimientos",
                    fontWeight = FontWeight.Bold,
                    color      = NavyDark,
                    fontSize   = 16.sp
                )
                Spacer(Modifier.height(4.dp))
            }

            // ── Lista de transacciones filtradas ─────────────
            // Widget: LazyColumn — equivalente al RecyclerView del curso
            items(transaccionesFiltradas) { tx ->
                FilaTransaccion(transaccion = tx)
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════
// M4 — PAGOS  |  HU-08
// Layout: Column vertical (equivalente a LinearLayout orientation=vertical)
// Widgets: ExposedDropdownMenuBox (Spinner) + OutlinedTextField x2 + Button
// Requisito tarea: "Spinner + 2 EditText + Button + AlertDialog de confirmación"
// BONUS: pasa datos a ConfirmacionPagoScreen como extras de ruta
// ══════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagosScreen(
    onBack: () -> Unit,
    onConfirmar: (servicio: String, monto: String, contrato: String) -> Unit = { _, _, _ -> }
) {
    // Estados del formulario
    var servicioSeleccionado by remember { mutableStateOf(DemoData.servicios.first().nombre) }
    var expandido            by remember { mutableStateOf(false) }
    var numeroContrato       by remember { mutableStateOf("") }
    var monto                by remember { mutableStateOf("") }
    var mostrarErrores       by remember { mutableStateOf(false) }

    // Validaciones individuales en tiempo real
    val contratoValido = numeroContrato.length >= 6
    val montoValido    = monto.toDoubleOrNull()?.let { it > 0 } ?: false
    val formularioValido = contratoValido && montoValido

    Scaffold(
        topBar = { MiBancoTopBar("Pago de Servicios", mostrarBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text("Datos del servicio", fontWeight = FontWeight.SemiBold, color = NavyDark)

            // ── Spinner de servicios (ExposedDropdownMenuBox) ─
            // Widget equivalente al Spinner XML del curso
            ExposedDropdownMenuBox(
                expanded         = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value         = servicioSeleccionado,
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Servicio") },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expandido) },
                    modifier      = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded         = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    DemoData.servicios.forEach { srv ->
                        DropdownMenuItem(
                            text    = { Text(srv.nombre) },
                            onClick = { servicioSeleccionado = srv.nombre; expandido = false }
                        )
                    }
                }
            }

            // ── EditText 1: número de contrato ───────────────
            // Widget: OutlinedTextField con validación (borde rojo si falla)
            OutlinedTextField(
                value         = numeroContrato,
                onValueChange = { numeroContrato = it },
                label         = { Text("Número de contrato") },
                leadingIcon   = { Icon(Icons.Default.Article, null, tint = NavyPrimary) },
                singleLine    = true,
                isError       = mostrarErrores && !contratoValido,
                supportingText = {
                    if (mostrarErrores && !contratoValido)
                        Text("Mínimo 6 caracteres", color = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier.fillMaxWidth()
            )

            // ── EditText 2: monto ─────────────────────────────
            // Widget: OutlinedTextField numérico con validación
            OutlinedTextField(
                value         = monto,
                onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) monto = it },
                label         = { Text("Monto a pagar (S/)") },
                leadingIcon   = { Icon(Icons.Default.AttachMoney, null, tint = NavyPrimary) },
                singleLine    = true,
                isError       = mostrarErrores && !montoValido,
                supportingText = {
                    if (mostrarErrores && !montoValido)
                        Text("Ingresa un monto válido mayor a 0", color = MaterialTheme.colorScheme.error)
                },
                modifier = Modifier.fillMaxWidth()
            )

            // ── Card de resumen (visible cuando el formulario es válido) ─
            if (formularioValido) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape  = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("✓ Listo para confirmar",
                            color = GreenPositive, fontWeight = FontWeight.Bold)
                        Text("Servicio: $servicioSeleccionado")
                        Text("Contrato: $numeroContrato")
                        Text("Monto: S/ %,.2f".format(monto.toDouble()))
                    }
                }
            }

            // ── Botón Confirmar Pago ──────────────────────────
            // Widget: Button habilitado solo cuando formularioValido = true
            // BONUS: navega a ConfirmacionPagoScreen pasando datos como extras
            Button(
                onClick = {
                    mostrarErrores = true
                    if (formularioValido) {
                        onConfirmar(servicioSeleccionado, monto, numeroContrato)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = if (formularioValido) NavyPrimary else Color.Gray
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Confirmar Pago", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}


// ══════════════════════════════════════════════════════════════
// M4 BONUS — CONFIRMACIÓN DE PAGO
// Recibe datos pasados desde PagosScreen como extras de ruta
// Equivalente a: intent.getStringExtra("servicio") en PagosActivity
// ══════════════════════════════════════════════════════════════
@Composable
fun ConfirmacionPagoScreen(
    servicio: String,     // recibido como extra (putExtra equivalente)
    monto: String,        // recibido como extra
    contrato: String,     // recibido como extra
    onBack: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = { MiBancoTopBar("Confirmación de Pago", mostrarBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ícono de éxito
            Icon(Icons.Default.CheckCircle, null,
                tint = GreenPositive, modifier = Modifier.size(72.dp))

            Text("¡Pago Realizado!", fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold, color = NavyDark)

            // Datos recibidos del formulario de Pagos
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                shape  = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Comprobante de pago",
                        fontWeight = FontWeight.Bold, color = NavyDark)
                    HorizontalDivider()
                    // Datos recibidos como "extras" desde PagosScreen
                    FilaComprobante("Servicio", servicio)
                    FilaComprobante("N° Contrato", contrato)
                    FilaComprobante("Monto pagado", "S/ %,.2f".format(monto.toDoubleOrNull() ?: 0.0))
                }
            }

            Button(
                onClick  = onVolver,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Text("Volver al Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilaComprobante(label: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = GrayMedium, fontSize = 13.sp)
        Text(valor, fontWeight = FontWeight.Medium, color = NavyDark, fontSize = 13.sp)
    }
}


// ══════════════════════════════════════════════════════════════
// M5 — PRÉSTAMOS  |  HU-10
// Layout: Column con scroll
// Widgets: Slider (SeekBar) + FilterChip (plazo y tasa) + Card resultado
// Requisito tarea: "Slider + chips + cálculo de cuota en tiempo real"
// ══════════════════════════════════════════════════════════════
@Composable
fun PrestamosScreen(onBack: () -> Unit) {
    // Estados del simulador — al cambiar cualquiera, la cuota se recalcula
    var monto      by remember { mutableStateOf(5000f) }
    var plazoIndex by remember { mutableStateOf(1) }
    var tasaIndex  by remember { mutableStateOf(0) }

    val plazos = listOf(6, 12, 18, 24, 36, 48)
    val tasas  = listOf(18.0, 24.0, 30.0, 36.0)

    // Recálculo automático en tiempo real usando derivedStateOf
    val cuota by remember(monto, plazoIndex, tasaIndex) {
        derivedStateOf {
            SimuladorPrestamo(
                monto     = monto.toDouble(),
                tasaAnual = tasas[tasaIndex],
                cuotas    = plazos[plazoIndex]
            ).calcularCuota()
        }
    }

    val totalPagar = cuota * plazos[plazoIndex]
    val intereses  = totalPagar - monto

    Scaffold(
        topBar = { MiBancoTopBar("Simulador de Préstamos", mostrarBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ── Card resultado principal ──────────────────────
            // Widget: Card con NavyPrimary + cuota en fontSize 34sp
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                shape  = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier            = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Cuota mensual estimada", color = GoldLight, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    // Cuota en el número más grande (24sp mínimo según rúbrica)
                    Text(
                        text       = "S/ %,.2f".format(cuota),
                        fontSize   = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.White
                    )
                    Text(
                        "por ${plazos[plazoIndex]} meses",
                        color = Color.White.copy(0.7f), fontSize = 13.sp
                    )
                }
            }

            // ── Slider de monto ───────────────────────────────
            // Widget: Slider = SeekBar de Compose
            // onValueChange equivale al onSeekBarChangeListener del curso
            Column {
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Monto del préstamo", fontWeight = FontWeight.Medium, color = NavyDark)
                    Text("S/ %,.0f".format(monto), fontWeight = FontWeight.Bold, color = NavyPrimary)
                }
                Slider(
                    value         = monto,
                    onValueChange = { monto = it },   // actualiza cuota en tiempo real
                    valueRange    = 1000f..50000f,
                    steps         = 48,
                    colors        = SliderDefaults.colors(
                        activeTrackColor = NavyPrimary, thumbColor = NavyPrimary
                    )
                )
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("S/ 1,000", fontSize = 11.sp, color = GrayMedium)
                    Text("S/ 50,000", fontSize = 11.sp, color = GrayMedium)
                }
            }

            // ── Chips de plazo ────────────────────────────────
            // Widget: FilterChip — seleccionado tiene fondo NavyPrimary
            Column {
                Text("Plazo", fontWeight = FontWeight.Medium, color = NavyDark)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    plazos.forEachIndexed { i, p ->
                        FilterChip(
                            selected = plazoIndex == i,
                            onClick  = { plazoIndex = i },
                            label    = { Text("${p}m", fontSize = 12.sp) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor     = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Chips de tasa anual ───────────────────────────
            // Widget: FilterChip — seleccionado tiene fondo GoldAccent
            Column {
                Text("Tasa anual", fontWeight = FontWeight.Medium, color = NavyDark)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasas.forEachIndexed { i, t ->
                        FilterChip(
                            selected = tasaIndex == i,
                            onClick  = { tasaIndex = i },
                            label    = { Text("${t.toInt()}%", fontSize = 12.sp) },
                            colors   = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor     = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Card de resumen ───────────────────────────────
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                shape  = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Resumen", fontWeight = FontWeight.SemiBold, color = NavyDark)
                    HorizontalDivider()
                    FilaResumen("Monto solicitado",  "S/ %,.2f".format(monto))
                    FilaResumen("Total intereses",   "S/ %,.2f".format(intereses))
                    FilaResumen("Total a pagar",     "S/ %,.2f".format(totalPagar))
                }
            }

            // ── DESAFÍO: Tabla de primeras 6 cuotas ──────────
            // Muestra mes, cuota, capital amortizado e interés del mes
            val r = tasas[tasaIndex] / 100.0 / 12.0
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape  = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tabla de amortización (primeras 6 cuotas)",
                        fontWeight = FontWeight.SemiBold, color = NavyDark, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    // Encabezados
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Mes", Modifier.weight(0.5f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Cuota", Modifier.weight(1f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Capital", Modifier.weight(1f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Interés", Modifier.weight(1f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                    // Calcular primeras 6 cuotas de la tabla de amortización
                    var saldoRestante = monto.toDouble()
                    repeat(minOf(6, plazos[plazoIndex])) { i ->
                        val interesMes  = saldoRestante * r
                        val capitalMes  = cuota - interesMes
                        saldoRestante  -= capitalMes
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text("${i + 1}", Modifier.weight(0.5f), fontSize = 11.sp, color = NavyDark)
                            Text("S/ %,.0f".format(cuota), Modifier.weight(1f), fontSize = 11.sp, color = NavyDark)
                            Text("S/ %,.0f".format(capitalMes), Modifier.weight(1f), fontSize = 11.sp, color = GreenPositive)
                            Text("S/ %,.0f".format(interesMes), Modifier.weight(1f), fontSize = 11.sp, color = RedNegative)
                        }
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                    }
                }
            }

            Button(
                onClick  = { },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Text("Solicitar préstamo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilaResumen(label: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = GrayMedium, fontSize = 13.sp)
        Text(valor, fontWeight = FontWeight.Medium, color = NavyDark, fontSize = 13.sp)
    }
}


// ══════════════════════════════════════════════════════════════
// M6 — AHORRO  |  HU-12
// Layout: Column con scroll
// Widgets: LinearProgressIndicator + tabla de proyección 6 meses
// Requisito tarea: "LinearProgressIndicator + tabla de proyección"
// ══════════════════════════════════════════════════════════════
@Composable
fun AhorroScreen(onBack: () -> Unit) {
    val ahorro = DemoData.cuentaAhorro

    // Estado mutable del saldo — se actualiza al hacer depósitos
    var saldoActual       by remember { mutableStateOf(ahorro.saldo) }
    var deposito          by remember { mutableStateOf("") }
    var mostrarConfirm    by remember { mutableStateOf(false) }
    var depositoRealizado by remember { mutableStateOf(false) }
    var ultimoDeposito    by remember { mutableStateOf(0.0) }

    // Porcentaje recalculado en tiempo real
    val pct           = (saldoActual / ahorro.meta).coerceIn(0.0, 1.0).toFloat()
    val metaAlcanzada = saldoActual >= ahorro.meta

    // Emoji motivacional según porcentaje de progreso
    val emoji = when {
        pct >= 0.75f -> "¡Casi lo logras! 🎯"
        pct >= 0.50f -> "¡Vas muy bien! 💪"
        pct >= 0.25f -> "¡Buen comienzo! 🌱"
        else         -> "Cada sol cuenta! 💰"
    }

    // Función que calcula meses restantes para alcanzar la meta
    fun calcularMesesParaMeta(saldo: Double): Int {
        val tasaMensual = ahorro.tasaInteres / 100.0 / 12.0
        var s = saldo; var meses = 0
        while (s < ahorro.meta && meses < 360) {
            s += s * tasaMensual + ahorro.depositoMensual
            meses++
        }
        return meses
    }

    // Tabla de proyección para los próximos 6 meses
    fun generarProyeccion(saldo: Double): List<FilaProyeccion> {
        val tasaMensual = ahorro.tasaInteres / 100.0 / 12.0
        var s = saldo
        return (1..6).map { mes ->
            val interes = s * tasaMensual
            s = (s + interes + ahorro.depositoMensual).coerceAtMost(ahorro.meta)
            FilaProyeccion(mes, ahorro.depositoMensual, interes, s)
        }
    }

    val mesesRestantes = calcularMesesParaMeta(saldoActual)
    val proyeccion     = generarProyeccion(saldoActual)

    // Calcular mes y año de llegada a la meta
    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, mesesRestantes) }
    val meses = arrayOf("Ene","Feb","Mar","Abr","May","Jun",
        "Jul","Ago","Sep","Oct","Nov","Dic")
    val fechaMeta = "${meses[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"

    Scaffold(
        topBar = { MiBancoTopBar("Cuenta de Ahorro", mostrarBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ── Banner de depósito exitoso ────────────────────
            if (depositoRealizado) {
                Card(colors = CardDefaults.cardColors(Color(0xFFE3F2FD)),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = NavyPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Depósito de S/ %,.2f realizado ✓".format(ultimoDeposito),
                            color = NavyPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // ── Tarjeta principal de ahorro con ProgressBar ───
            Card(colors = CardDefaults.cardColors(NavyPrimary),
                shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(ahorro.nombre, color = GoldLight, fontWeight = FontWeight.SemiBold)
                        Text(ahorro.plazo, color = Color.White.copy(0.7f), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Ahorrado", color = Color.White.copy(0.7f), fontSize = 12.sp)
                            // Saldo actualizado en tiempo real
                            Text("S/ %,.2f".format(saldoActual),
                                color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Meta", color = Color.White.copy(0.7f), fontSize = 12.sp)
                            Text("S/ %,.2f".format(ahorro.meta),
                                color = GoldLight, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    // ── LinearProgressIndicator ───────────────
                    // Widget: ProgressBar de Compose con height(14.dp) y esquinas redondeadas
                    // Se actualiza en tiempo real al depositar (pct cambia con saldoActual)
                    LinearProgressIndicator(
                        progress   = { pct },
                        modifier   = Modifier.fillMaxWidth().height(14.dp),
                        color      = if (metaAlcanzada) GoldAccent else GreenPositive,
                        trackColor = Color.White.copy(0.3f)
                    )
                    Spacer(Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("%.1f%% completado".format(pct * 100),
                            color = GoldLight, fontSize = 12.sp)
                        // Cuánto falta para la meta
                        if (!metaAlcanzada) {
                            Text("Faltan S/ %,.0f".format(ahorro.meta - saldoActual),
                                color = Color.White.copy(0.7f), fontSize = 12.sp)
                        } else {
                            Text("¡Meta alcanzada! 🎉", color = GoldLight, fontSize = 12.sp)
                        }
                    }

                    // Emoji motivacional según progreso
                    Spacer(Modifier.height(4.dp))
                    Text(emoji, color = GoldLight, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // ── Proyección de meses ───────────────────────────
            if (!metaAlcanzada) {
                Card(colors = CardDefaults.cardColors(Color(0xFFF0F4FF)),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null,
                            tint = NavyPrimary, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Alcanzarás tu meta en $mesesRestantes meses",
                                fontWeight = FontWeight.SemiBold, color = NavyDark)
                            Text("Aprox. $fechaMeta",
                                color = GrayMedium, fontSize = 13.sp)
                            Text("Depósito mensual: S/ %,.0f + interés %.1f%% anual"
                                .format(ahorro.depositoMensual, ahorro.tasaInteres),
                                color = GrayMedium, fontSize = 11.sp)
                        }
                    }
                }
            }

            // ── Tabla de proyección de 6 meses ───────────────
            // Requisito tarea: "tabla de proyección de 6 meses"
            Card(colors = CardDefaults.cardColors(Color.White),
                shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Proyección próximos 6 meses",
                        fontWeight = FontWeight.SemiBold, color = NavyDark)
                    Spacer(Modifier.height(8.dp))
                    // Encabezados de la tabla
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Mes",      Modifier.weight(0.5f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Depósito", Modifier.weight(1f),   fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Interés",  Modifier.weight(1f),   fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                        Text("Saldo",    Modifier.weight(1.2f), fontSize = 11.sp, color = GrayMedium, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                    // Filas de proyección
                    proyeccion.forEach { fila ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                            Text("${fila.mes}", Modifier.weight(0.5f), fontSize = 11.sp, color = NavyDark)
                            Text("S/ %,.0f".format(fila.deposito), Modifier.weight(1f), fontSize = 11.sp, color = GreenPositive)
                            Text("S/ %,.0f".format(fila.interes),  Modifier.weight(1f), fontSize = 11.sp, color = GoldAccent)
                            Text("S/ %,.0f".format(fila.saldoProyectado), Modifier.weight(1.2f), fontSize = 11.sp, color = NavyPrimary, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(color = Color(0xFFEEEEEE))
                    }
                }
            }

            // ── Formulario de depósito ────────────────────────
            Text("Abonar a la meta", fontWeight = FontWeight.SemiBold, color = NavyDark)

            OutlinedTextField(
                value         = deposito,
                onValueChange = {
                    if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                        deposito = it; depositoRealizado = false
                    }
                },
                label       = { Text("Monto a depositar (S/)") },
                leadingIcon = { Icon(Icons.Default.Savings, null, tint = NavyPrimary) },
                singleLine  = true,
                modifier    = Modifier.fillMaxWidth()
            )

            // Widget: Button habilitado solo con monto válido y meta no alcanzada
            Button(
                onClick  = { mostrarConfirm = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled  = deposito.isNotBlank() && (deposito.toDoubleOrNull() ?: 0.0) > 0.0 && !metaAlcanzada,
                colors   = ButtonDefaults.buttonColors(containerColor = GreenPositive),
                shape    = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Depositar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // ── AlertDialog de confirmación del depósito ──────────────
    if (mostrarConfirm) {
        val montoNum = deposito.toDoubleOrNull() ?: 0.0
        AlertDialog(
            onDismissRequest = { mostrarConfirm = false },
            title = { Text("Confirmar depósito", fontWeight = FontWeight.Bold) },
            text  = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Meta: ${ahorro.nombre}")
                    Text("Depósito: S/ %,.2f".format(montoNum))
                    Text(
                        "Nuevo saldo: S/ %,.2f".format(
                            (saldoActual + montoNum).coerceAtMost(ahorro.meta)
                        ),
                        fontWeight = FontWeight.Medium, color = GreenPositive
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ultimoDeposito    = montoNum
                        saldoActual       = (saldoActual + montoNum).coerceAtMost(ahorro.meta)
                        deposito          = ""
                        mostrarConfirm    = false
                        depositoRealizado = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPositive)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarConfirm = false }) { Text("Cancelar") }
            }
        )
    }
}