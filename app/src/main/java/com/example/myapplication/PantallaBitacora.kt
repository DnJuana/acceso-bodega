    package com.example.myapplication

    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.safeDrawingPadding
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.material3.Button
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.FilterChip
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp

    // ============================================================================
    // PARTE 4 · Pantalla de bitácora
    //
    // ============================================================================
    @Composable
    fun PantallaBitacora(onVolver: () -> Unit) {
        val context = LocalContext.current
        var eventos by remember { mutableStateOf(Bitacora.leer(context).reversed()) }
        var soloRechazos by remember { mutableStateOf(false) }

        val eventosFiltrados = if (soloRechazos) {
            eventos.filter { it.contains("RECHAZADO", ignoreCase = true) }
        } else {
            eventos
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bitácora", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onVolver) {
                Text("Volver")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = soloRechazos,
                onClick = { soloRechazos = !soloRechazos },
                label = { Text("Solo rechazos") }
            )

            Button(
                onClick = { eventos = Bitacora.leer(context).reversed() }
            ) {
                Text("Actualizar")
            }
        }

        if (eventosFiltrados.isEmpty()) {
            Text(
                text = if (soloRechazos) {
                    "No hay intentos rechazados registrados."
                } else {
                    "No hay eventos registrados en la bitácora."
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(eventosFiltrados) { evento ->
                    val esRechazo = evento.contains("RECHAZADO", ignoreCase = true)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (esRechazo) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Text(
                            text = evento,
                            modifier = Modifier.padding(12.dp),
                            color = if (esRechazo) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (esRechazo) FontWeight.SemiBold else FontWeight.Normal,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}