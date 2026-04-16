package com.example.appmibancosem2.data.model

import java.text.NumberFormat
import java.util.Locale

// ══════════════════════════════════════════════════════════════
// MODELOS DE DATOS — Portal Financiero Mi Banco
// Tarea Semana 2 | Desarrollo de Aplicaciones Móviles
// ══════════════════════════════════════════════════════════════

// ── Cuenta bancaria (Corriente o Ahorro) ─────────────────────
data class Cuenta(
    val numero: String,
    val tipo: String,
    val saldo: Double,
    val titular: String
)

// ── Transacción bancaria ─────────────────────────────────────
data class Transaccion(
    val descripcion: String,
    val fecha: String,
    val monto: Double,        // negativo = débito, positivo = crédito
    val categoria: String = ""
) {
    fun esDebito() = monto < 0

    fun montoFormateado(): String {
        val fmt = NumberFormat.getNumberInstance(Locale("es", "PE"))
        fmt.minimumFractionDigits = 2
        fmt.maximumFractionDigits = 2
        return "S/ ${fmt.format(kotlin.math.abs(monto))}"
    }
}

// ── Servicio para el módulo de Pagos ─────────────────────────
data class Servicio(val nombre: String)

// ── Cuenta de Ahorro con meta y proyección ───────────────────
data class CuentaAhorro(
    val nombre: String,
    val saldo: Double,
    val meta: Double,
    val plazo: String,
    val tasaInteres: Double = 3.5,        // % anual
    val depositoMensual: Double = 500.0   // aporte mensual planificado
) {
    fun porcentaje() = (saldo / meta).coerceIn(0.0, 1.0).toFloat()
}

// ── Fila de proyección mensual de ahorro ─────────────────────
data class FilaProyeccion(
    val mes: Int,
    val deposito: Double,
    val interes: Double,
    val saldoProyectado: Double
)

// ── Simulador de Préstamo (Amortización Francesa) ────────────
data class SimuladorPrestamo(
    val monto: Double,
    val tasaAnual: Double,
    val cuotas: Int
) {
    // Fórmula: C = P·[r(1+r)^n] / [(1+r)^n - 1]
    fun calcularCuota(): Double {
        val r = tasaAnual / 12.0 / 100.0
        if (r == 0.0) return monto / cuotas
        val factor = Math.pow(1 + r, cuotas.toDouble())
        return monto * (r * factor) / (factor - 1)
    }
}

// ══════════════════════════════════════════════════════════════
// DATOS DEMO — Cliente Carlos Mendoza
// ══════════════════════════════════════════════════════════════
object DemoData {

    // M2: 2 tarjetas de cuenta (requisito: mínimo 2)
    val cuenta = Cuenta(
        numero  = "002-123456789",
        tipo    = "Cuenta Corriente",
        saldo   = 8_450.75,
        titular = "Carlos Mendoza Ríos"
    )

    val cuentaAhorroVista = Cuenta(
        numero  = "002-987654321",
        tipo    = "Cuenta Ahorro",
        saldo   = 12_875.00,
        titular = "Carlos Mendoza Ríos"
    )

    // M3: 10 transacciones (requisito: mínimo 8)
    val transacciones = listOf(
        Transaccion("Pago luz ENEL",          "28/06/2025", -145.60, "Servicios"),
        Transaccion("Depósito salario",       "25/06/2025", +3_500.00, "Ingresos"),
        Transaccion("Supermercado Wong",      "23/06/2025", -289.40, "Compras"),
        Transaccion("Transferencia recibida", "20/06/2025", +800.00, "Ingresos"),
        Transaccion("Netflix",                "18/06/2025", -39.90, "Entretenimiento"),
        Transaccion("Pago agua SEDAPAL",      "15/06/2025", -78.30, "Servicios"),
        Transaccion("Farmacia Inkafarma",     "12/06/2025", -56.80, "Salud"),
        Transaccion("Retiro cajero",          "10/06/2025", -200.00, "Efectivo"),
        Transaccion("Pago gas Cálidda",       "05/06/2025", -62.50, "Servicios"),
        Transaccion("Depósito intereses",     "01/06/2025", +37.25, "Ingresos")
    )

    // M4: Servicios disponibles para pagar
    val servicios = listOf(
        Servicio("Luz (ENEL)"),
        Servicio("Agua (SEDAPAL)"),
        Servicio("Gas (Cálidda)"),
        Servicio("Internet (Claro)"),
        Servicio("Teléfono (Movistar)"),
        Servicio("Cable (DirecTV)")
    )

    // M6: Meta de ahorro
    val cuentaAhorro = CuentaAhorro(
        nombre          = "Meta Viaje Europa",
        saldo           = 12_875.00,
        meta            = 20_000.00,
        plazo           = "Dic 2025",
        tasaInteres     = 3.5,
        depositoMensual = 500.0
    )

    // BONUS: IDs para paso de datos entre pantallas
    const val USER_ID   = "USR-0042"
    const val CUENTA_ID = "002-123456789"
}