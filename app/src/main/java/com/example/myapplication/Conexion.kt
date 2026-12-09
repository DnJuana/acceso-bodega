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
import com.example.myapplication.weather.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    val conexion: Conexion = remember { SimuladorConexion() }
    val weatherViewModel = remember { WeatherViewModel() }

    val eventosBitacora = remember(pantalla) {
        Bitacora.leer(context)
    }
    val accesosHoyCount = remember(eventosBitacora) {
        val hoy = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        eventosBitacora.count { evento ->
            evento.contains("ACCESO OK") && evento.contains(hoy)
        }.toString()
    }

    val usuarios = remember {
        mutableStateListOf<UsuarioAutorizado>().apply { addAll(AlmacenUsuarios.cargar(context)) }
    }
    var siguienteId by remember { mutableStateOf((usuarios.maxOfOrNull { it.id } ?: 0) + 1) }
    var editando by remember { mutableStateOf<UsuarioAutorizado?>(null) }

    when (pantalla) {
        "login" -> PantallaLogin(
            onLoginOk = { pantalla = "dashboard" }
        )
        "dashboard" -> WarehouseDashboardScreen(
            weatherViewModel = weatherViewModel,
            accesosHoy = accesosHoyCount,
            usuariosActivos = usuarios.size.toString(),
            onNavigateToPanel = { pantalla = "panel" },
            onNavigateToBitacora = { pantalla = "bitacora" },
            onNavigateToUsuarios = { pantalla = "usuarios" },
            onNavigateToLogin = {
                conexion.cerrar()
                pantalla = "login"
            }
        )
        "panel" -> PantallaPanel(
            conexion = conexion,
            weatherViewModel = weatherViewModel,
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
            onVolver = { pantalla = "dashboard" }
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
            onVolver = { pantalla = "dashboard" }
        )
    }
}
