package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// ============================================================================
// PARTE 2 · Lista de usuarios autorizados (Ver y Eliminar del CRUD)
// Rúbrica: indicadores 2 y 3
// ============================================================================
@Composable
fun PantallaListaUsuarios(
    usuarios: List<UsuarioAutorizado>,
    onNuevo: () -> Unit,
    onEditar: (UsuarioAutorizado) -> Unit,
    onEliminar: (UsuarioAutorizado) -> Unit,
    onVolver: () -> Unit
) {
    var aEliminar by remember { mutableStateOf<UsuarioAutorizado?>(null) }
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Usuarios autorizados", style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onVolver) { Text("Volver") }
            }

            if (usuarios.isEmpty()) {
                Text("No hay usuarios. Presiona + para agregar uno.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(usuarios) { u ->
                        TarjetaUsuario(u, onEditar = { onEditar(u) }, onEliminar = { aEliminar = u })
                    }
                }
            }
        }
    }
    aEliminar?.let { u ->
        AlertDialog(
            onDismissRequest = { aEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Seguro que quieres eliminar a ${u.nombre}? Su tarjeta dejará de abrir la bodega.") },
            confirmButton = {
                TextButton(onClick = { onEliminar(u); aEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { aEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun TarjetaUsuario(u: UsuarioAutorizado, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(u.nombre, style = MaterialTheme.typography.titleMedium)
                // El código de la tarjeta no se puede mostrar: solo tenemos su hash.
                Text("${u.rol} · tarjeta ${u.tagHash.take(8)}…")
            }
            TextButton(onClick = onEditar) { Text("Editar") }
            TextButton(onClick = onEliminar) { Text("Eliminar") }
        }
    }
}
