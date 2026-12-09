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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.weather.WeatherViewModel

@Composable
fun PantallaPanel(
    conexion: Conexion,
    weatherViewModel: WeatherViewModel,
    usuarios: List<UsuarioAutorizado>,
    onUsuarios: () -> Unit,
    onBitacora: () -> Unit,
    onSalir: () -> Unit
) {
    val context = LocalContext.current
    val weatherState by weatherViewModel.uiState.collectAsState()

    var conectado by remember { mutableStateOf(false) }
    var permisoDenegado by remember { mutableStateOf(false) }
    var estadoPuerta by remember { mutableStateOf("CERRADA") }
    var resultado by remember { mutableStateOf("") }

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

    LaunchedEffect(Unit) {
        weatherViewModel.fetchWeather()
    }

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
                        weatherState.isLoading -> "Santiago: consultando temperatura..."
                        weatherState.errorMessage != null -> "Clima no disponible (${weatherState.errorMessage})"
                        weatherState.temperature.isNotBlank() -> "Santiago: ${weatherState.temperature}"
                        else -> "Santiago: sin datos"
                    }
                )
                TextButton(onClick = { weatherViewModel.fetchWeather() }) {
                    Text("Actualizar clima")
                }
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

        // --- Leer tarjeta (indicadores 13 y 15) ---
        Button(
            onClick = {
                conexion.enviar(MensajesBodega.pedirTag())
                val respuesta = conexion.recibir()
                val campos = respuesta?.let { Protocolo.leer(it) }

                if (campos == null) {
                    val msg = "Mensaje inválido: $respuesta"
                    resultado = msg
                    Bitacora.registrar(context, "ERROR_TRAMA | $msg")
                    return@Button
                }

                if (campos.size >= 3 && campos[0] == "DAT" && campos[1] == "TAG") {
                    val codigo = campos[2]
                    val usuario = ControlAcceso.buscarUsuario(codigo, usuarios)
                    if (usuario == null) {
                        ControlAcceso.registrarRechazo(context, codigo)
                        resultado = "Acceso rechazado para TAG: $codigo"
                    } else {
                        conexion.enviar(MensajesBodega.abrirPuerta())
                        val ack = conexion.recibir()
                        if (ack != null && ack.contains("ACK,PUERTA,OPEN")) {
                            estadoPuerta = "ABIERTA"
                            ControlAcceso.registrarAcceso(context, usuario)
                            resultado = "Puerta ABIERTA — Acceso autorizado: ${usuario.nombre}"
                        } else {
                            val err = "Sin confirmación de apertura: $ack"
                            resultado = err
                            Bitacora.registrar(context, "ERROR_PUERTA | $err")
                        }
                    }
                } else {
                    val msg = "Trama inesperada al leer TAG: $respuesta"
                    resultado = msg
                    Bitacora.registrar(context, "ERROR_TRAMA | $msg")
                }
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Leer tarjeta") }
        Spacer(modifier = Modifier.height(8.dp))

        // --- Cerrar puerta ---
        OutlinedButton(
            onClick = {
                conexion.enviar(MensajesBodega.cerrarPuerta())
                val ack = conexion.recibir()
                if (ack != null && ack.contains("ACK,PUERTA,CLOSE")) {
                    estadoPuerta = "CERRADA"
                    resultado = "Puerta CERRADA"
                    Bitacora.registrar(context, "PUERTA | CERRADA ($ack)")
                } else {
                    val err = "Error al cerrar puerta: $ack"
                    resultado = err
                    Bitacora.registrar(context, "PUERTA | $err")
                }
            },
            enabled = conectado,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cerrar puerta") }
        Spacer(modifier = Modifier.height(8.dp))

        // --- Probar mensaje corrupto (indicador 13) ---
        OutlinedButton(
            onClick = {
                conexion.enviar(MensajesBodega.corrupto())
                val resp = conexion.recibir() ?: "Sin respuesta"
                resultado = "Respuesta mensaje corrupto: $resp"
                Bitacora.registrar(context, "MENSAJE_CORRUPTO | $resp")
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