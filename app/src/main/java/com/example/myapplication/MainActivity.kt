package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.ui.theme.MyApplicationTheme

// ============================================================================
// PARTE 1 · Estructura y navegación entre pantallas
// Rúbrica: indicador 1 (proyecto organizado en archivos por pantalla)
// Pantallas: login -> panel (bodega) -> usuarios -> formulario, y bitácora.
// ============================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppBodega()
                }
            }
        }
    }
}

@Composable
fun AppBodega() {
    val context = LocalContext.current
    var pantalla by remember { mutableStateOf("login") }

    // Una sola conexión para toda la app. Las pantallas solo ven "Conexion".
    // Para usar hardware real bastaría cambiar esta línea por BluetoothConexion().
    val conexion: Conexion = remember { SimuladorConexion() }

    // Lista de usuarios autorizados (CRUD, Parte 2)
    val usuarios = remember {
        mutableStateListOf<UsuarioAutorizado>().apply { addAll(AlmacenUsuarios.cargar(context)) }
    }
    var siguienteId by remember { mutableStateOf((usuarios.maxOfOrNull { it.id } ?: 0) + 1) }
    var editando by remember { mutableStateOf<UsuarioAutorizado?>(null) }

    when (pantalla) {
        "login" -> PantallaLogin(
            onLoginOk = { pantalla = "panel" }
        )
        "panel" -> PantallaPanel(
            conexion = conexion,
            usuarios = usuarios,
            onUsuarios = { pantalla = "usuarios" },
            onBitacora = { pantalla = "bitacora" },
            onSalir = {
                conexion.cerrar()
                pantalla = "login"
            }
        )
        "usuarios" -> PantallaListaUsuarios(
            usuarios = usuarios,
            onNuevo = { editando = null; pantalla = "form" },
            onEditar = { editando = it; pantalla = "form" },
            onEliminar = {
                usuarios.remove(it)
                AlmacenUsuarios.guardar(context, usuarios)
                Bitacora.registrar(context, "USUARIO ELIMINADO | ${it.nombre}")
            },
            onVolver = { pantalla = "panel" }
        )
        "form" -> PantallaFormularioUsuario(
            usuario = editando,
            tagsUsados = usuarios.filter { it.id != editando?.id }.map { it.tagHash },
            onGuardar = { nombre, rol, codigoTarjeta ->
                val actual = editando
                if (actual == null) {
                    usuarios.add(
                        UsuarioAutorizado(siguienteId, nombre, rol, ControlAcceso.hashTag(codigoTarjeta))
                    )
                    siguienteId++
                    Bitacora.registrar(context, "USUARIO CREADO | $nombre")
                } else {
                    // Si el código viene vacío al editar, se mantiene la tarjeta actual
                    val nuevoHash =
                        if (codigoTarjeta.isBlank()) actual.tagHash else ControlAcceso.hashTag(codigoTarjeta)
                    val i = usuarios.indexOfFirst { it.id == actual.id }
                    usuarios[i] = actual.copy(nombre = nombre, rol = rol, tagHash = nuevoHash)
                    Bitacora.registrar(context, "USUARIO EDITADO | $nombre")
                }
                AlmacenUsuarios.guardar(context, usuarios)
                pantalla = "usuarios"
            },
            onCancelar = { pantalla = "usuarios" }
        )
        "bitacora" -> PantallaBitacora(
            onVolver = { pantalla = "panel" }
        )
    }
}
