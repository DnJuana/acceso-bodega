package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// ============================================================================
// PARTE 5 · Panel de la bodega (pantalla principal después del login)
// Rúbrica: indicador 11 (temperatura de Santiago junto al estado de la puerta),
//          indicador 13 (mostrar errores de mensajes inválidos) e
//          indicador 15 (flujo completo de la demo):
//   login -> conectar -> leer TAG -> verificar usuario -> abrir puerta -> ACK -> registro
// Esta pantalla solo usa la interfaz Conexion (nunca SimuladorConexion).
// ============================================================================
@Composable
fun PantallaPanel(
    conexion: Conexion,
    usuarios: List<UsuarioAutorizado>,
    onUsuarios: () -> Unit,
    onBitacora: () -> Unit,
    onSalir: () -> Unit
) {
    val context = LocalContext.current
    var conectado by remember { mutableStateOf(false) }
    var permisoDenegado by remember { mutableStateOf(false) }
    var estadoPuerta by remember { mutableStateOf("CERRADA") }
    var temperatura by remember { mutableStateOf<Double?>(null) }
    var climaFallo by remember { mutableStateOf(false) }
    var resultado by remember { mutableStateOf("") }   // último resultado o error

    // Permisos de Bluetooth (Parte 1). Se piden al presionar "Conectar".
    val pedirPermisos = rememberPedirPermisosBluetooth { concedido ->
        if (concedido) {
            permisoDenegado = false
            conectado = conexion.conectar()
            resultado = if (conectado) "Conectado al lector" else "No se pudo conectar"
            Bitacora.registrar(context, "CONEXION | $resultado")
        } else {
            permisoDenegado = true
            Bitacora.registrar(context, "CONEXION | permiso Bluetooth denegado")
        }
    }

    // TODO PARTE 5: consultar la temperatura al abrir el panel, por ejemplo:
    //  LaunchedEffect(Unit) { ApiClima.temperatura { t -> temperatura = t; climaFallo = (t == null) } }
    //  y dejar el botón "Actualizar" para reintentar. Probar con y sin internet.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Panel de la bodega", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onSalir) { Text("Salir") }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // --- Estado de la puerta + temperatura exterior (indicador 11) ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Puerta: $estadoPuerta", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    when {
                        temperatura != null -> "Santiago: $temperatura °C"
                        climaFallo -> "Clima no disponible (sin internet o tiempo agotado)"
                        else -> "Santiago: sin datos"
                    }
                )
                TextButton(onClick = {
                    // TODO PARTE 5: ApiClima.temperatura { ... } y manejar el null
                }) { Text("Actualizar clima") }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // --- Conexión ---
        Text(if (conectado) "Lector: conectado" else "Lector: desconectado")
        if (permisoDenegado) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Sin permiso de Bluetooth no se puede conectar al lector",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Necesitamos permiso de Bluetooth para comunicarse con el lector de tarjetas y controlar la cerradura de la bodega. Si ya no aparece la ventana del sistema, actívalo en Ajustes.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pedirPermisos() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reintentar")
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Abrir Ajustes")
                        }
                    }
                }
            }
        }
        Button(
            onClick = { pedirPermisos() },
            enabled = !conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Conectar") }
        Spacer(modifier = Modifier.height(8.dp))

        // --- Flujo principal (indicadores 13 y 15) ---
        Button(
            onClick = {
                // TODO PARTE 5: flujo completo
                //  1. conexion.enviar(MensajesBodega.pedirTag())
                //  2. val r = conexion.recibir(); val campos = r?.let { Protocolo.leer(it) }
                //  3. Si campos == null -> descartar, mostrar "Mensaje inválido: $r" y registrar
                //  4. Si es DAT,TAG,<codigo> -> val u = ControlAcceso.buscarUsuario(codigo, usuarios)
                //  5. u == null -> ControlAcceso.registrarRechazo(context, codigo); mostrar rechazo
                //  6. u != null -> enviar MensajesBodega.abrirPuerta(), leer respuesta,
                //     solo si llega ACK,PUERTA,OPEN -> estadoPuerta = "ABIERTA" y
                //     ControlAcceso.registrarAcceso(context, u)
                resultado = "TODO PARTE 5: leer tarjeta (${usuarios.size} usuarios cargados)"
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Leer tarjeta") }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                // TODO PARTE 5: enviar MensajesBodega.cerrarPuerta(), esperar ACK,PUERTA,CLOSE,
                //  actualizar estadoPuerta y registrar en la bitácora
                resultado = "TODO PARTE 5: cerrar puerta"
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cerrar puerta") }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                // TODO PARTE 5: demo del indicador 13. Enviar MensajesBodega.corrupto(),
                //  el simulador responde ERR,CHK -> mostrar el error y registrarlo
                resultado = "TODO PARTE 5: enviar mensaje corrupto"
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Probar mensaje corrupto") }
        Spacer(modifier = Modifier.height(12.dp))

        if (resultado.isNotEmpty()) {
            Text(resultado, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // --- Navegación ---
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onUsuarios) { Text("Usuarios") }
            OutlinedButton(onClick = onBitacora) { Text("Bitácora") }
        }
    }
}