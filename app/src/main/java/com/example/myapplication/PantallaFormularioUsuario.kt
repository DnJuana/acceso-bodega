package com.example.myapplication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.material3.RadioButton
import androidx.compose.ui.Alignment

// ============================================================================
// PARTE 2 · Formulario Crear / Editar usuario autorizado
// Rúbrica: indicador 2 (crear, editar, con validación de campos)
// Devuelve el código de tarjeta EN CLARO a MainActivity, que lo convierte en hash
// con ControlAcceso.hashTag(...) antes de guardarlo. Aquí nunca se guarda.
// ============================================================================
val ROLES = listOf("Administrador", "Bodeguero", "Visita")

@Composable
fun PantallaFormularioUsuario(
    usuario: UsuarioAutorizado?,
    tagsUsados: List<String>,
    onGuardar: (nombre: String, rol: String, codigoTarjeta: String) -> Unit,
    onCancelar: () -> Unit
) {
    val esNuevo = usuario == null
    var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
    var rol by remember { mutableStateOf(usuario?.rol ?: "") }
    var codigo by remember { mutableStateOf("") }   // nunca se precarga: solo hay hash
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp)
    ) {
        Text(
            text = if (esNuevo) "Nuevo usuario autorizado" else "Editar usuario",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Rol")
        Row(verticalAlignment = Alignment.CenterVertically) {
            ROLES.forEach { opcion ->
                RadioButton(selected = rol == opcion, onClick = { rol = opcion })
                Text(opcion)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = codigo, onValueChange = { codigo = it },
            label = { Text(if (esNuevo) "Código de tarjeta" else "Nuevo código (vacío = mantener)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (error.isNotEmpty()) {
            Text(error, color = Color(0xFFC62828))
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
            Button(onClick = {
                val cod = codigo.trim().uppercase()
                error = when {
                    nombre.isBlank() -> "El nombre es obligatorio"
                    rol.isBlank() -> "Elige un rol"
                    esNuevo && cod.isEmpty() -> "El código de tarjeta es obligatorio"
                    cod.isNotEmpty() && !cod.matches(Regex("[0-9A-F]{8}")) ->
                        "La tarjeta debe tener 8 caracteres (0-9, A-F)"
                    cod.isNotEmpty() && ControlAcceso.hashTag(cod) in tagsUsados ->
                        "Esa tarjeta ya pertenece a otro usuario"
                    else -> ""
                }
                if (error.isEmpty()) onGuardar(nombre.trim(), rol, cod)
            }) { Text("Guardar") }
        }
    }
}
