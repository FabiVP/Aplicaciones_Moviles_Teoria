package com.example.appmibancosem2.navigation

// ══════════════════════════════════════════════════════════════
// RUTAS DE NAVEGACIÓN — Portal Financiero Mi Banco
// Equivalente a los Intents explícitos del curso
// Cada objeto = una "Activity" en el enfoque clásico
// ══════════════════════════════════════════════════════════════
sealed class Screen(val route: String) {

    /** M1 — Pantalla de ingreso */
    object Login : Screen("login")

    /** M2 — Dashboard con tarjetas y accesos rápidos */
    object Dashboard : Screen("dashboard")

    /** M3 — Historial de transacciones con filtro */
    object Transacciones : Screen("transacciones")

    /** M4 — Formulario de pago de servicios */
    object Pagos : Screen("pagos")

    /** M5 — Simulador de préstamos */
    object Prestamos : Screen("prestamos")

    /** M6 — Meta de ahorro con proyección */
    object Ahorro : Screen("ahorro")

    // BONUS: ruta con parámetros (paso de datos entre pantallas)
    // Equivalente a: intent.putExtra("servicio", servicio)
    /** M4 BONUS — Confirmación de pago con datos del formulario */
    object ConfirmacionPago : Screen("confirmacion/{servicio}/{monto}/{contrato}") {
        fun crearRuta(servicio: String, monto: String, contrato: String) =
            "confirmacion/$servicio/$monto/$contrato"
    }
}