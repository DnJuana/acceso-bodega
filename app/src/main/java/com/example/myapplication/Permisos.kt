package com.example.myapplication

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat

// ============================================================================
// PARTE 1 · Permisos de Bluetooth en tiempo de ejecución
// Rúbrica: indicador 5 (se piden en ejecución y hay flujo claro si se deniegan)
// Los permisos también están declarados en AndroidManifest.xml.
// ============================================================================
object PermisosBluetooth {

    // Android 12+ (API 31) usa BLUETOOTH_CONNECT/SCAN; antes, ubicación.
    fun requeridos(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        else
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

    fun concedidos(context: Context): Boolean =
        requeridos().all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
}

// Devuelve una función que, al llamarla, pide los permisos y luego llama a
// onResultado(true/false). La usa PantallaPanel antes de "Conectar".
@Composable
fun rememberPedirPermisosBluetooth(onResultado: (Boolean) -> Unit): () -> Unit {
    // TODO PARTE 1:
    //  val context = LocalContext.current
    //  val launcher = rememberLauncherForActivityResult(
    //      ActivityResultContracts.RequestMultiplePermissions()
    //  ) { resultado -> onResultado(resultado.values.all { it }) }
    //  return { if (PermisosBluetooth.concedidos(context)) onResultado(true)
    //           else launcher.launch(PermisosBluetooth.requeridos()) }
    //
    //  Flujo de permiso denegado: el panel muestra un mensaje que explica por qué
    //  se necesita y un botón para reintentar (o abrir Ajustes).
    return { onResultado(true) }   // TEMPORAL: simula permiso concedido. QUITAR.
}
