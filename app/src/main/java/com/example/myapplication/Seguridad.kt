package com.example.myapplication

import android.content.Context
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


fun sha256(texto: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(texto.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

// Fecha y hora actuales para las bitácoras. 26-11-2026 17:30:05
fun ahora(): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())


object Bitacora {
    private const val ARCHIVO = "bitacora_iot"
    private const val CLAVE = "eventos"

    fun registrar(context: Context, evento: String) {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val anterior = prefs.getString(CLAVE, "") ?: ""
        prefs.edit().putString(CLAVE, anterior + ahora() + " | " + evento + "\n").apply()
    }

    fun leer(context: Context): List<String> {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val texto = prefs.getString(CLAVE, "") ?: ""
        return texto.lines().filter { it.isNotBlank() }
    }
}
