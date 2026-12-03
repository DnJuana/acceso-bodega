package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// ============================================================================
// PARTE 4 · Pantalla de bitácora
// Rúbrica: indicador 10 (bitácora con fecha y hora, guardada y visible en la app)
// La bitácora en sí está en Seguridad.kt (objeto Bitacora, del kit).
// ============================================================================
@Composable
fun PantallaBitacora(onVolver: () -> Unit) {
    // TODO PARTE 4:
    //  val context = LocalContext.current
    //  val eventos = remember { Bitacora.leer(context).reversed() }  // más nuevo primero
    //  Mostrar con LazyColumn. Ideas: destacar en rojo los "RECHAZADO",
    //  filtro "solo rechazos", botón para limpiar (¿quién debería poder hacerlo?).

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bitácora", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onVolver) { Text("Volver") }
        }
        Text("TODO PARTE 4: listar los eventos de Bitacora.leer(context)")
    }
}
