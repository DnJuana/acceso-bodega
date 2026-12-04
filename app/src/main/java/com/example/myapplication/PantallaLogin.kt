package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

// ============================================================================
// PARTE 1 · Pantalla de login
// Rúbrica: indicadores 2 (login) y 8 (hash SHA-256). La validación está en Cuentas.kt
// ============================================================================
@Composable
fun PantallaLogin(onLoginOk: () -> Unit) {
    val context = LocalContext.current
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Acceso a Bodega", style = MaterialTheme.typography.headlineLarge)
        Text("Inicia sesión para continuar")
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Usuario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828))
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                val userLimpio = usuario.trim()
                if (userLimpio.isEmpty() || clave.isEmpty()) {
                    error = "Ingresa usuario y contraseña"
                    return@Button
                }

                if (Cuentas.validar(userLimpio, clave)) {
                    error = ""
                    Bitacora.registrar(context, "LOGIN OK | $userLimpio")
                    onLoginOk()
                } else {
                    error = "Usuario o contraseña incorrectos"
                    Bitacora.registrar(context, "LOGIN FALLIDO | $userLimpio")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }
    }
}
