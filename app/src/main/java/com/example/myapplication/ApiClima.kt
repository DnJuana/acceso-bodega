package com.example.myapplication

import org.json.JSONObject
import java.net.URL

// Consume la API pública Open-Meteo (gratis, sin clave) para Santiago de Chile.
// Requiere en AndroidManifest.xml, antes de <application>:
//   <uses-permission android:name="android.permission.INTERNET" />
// La consulta se hace en un hilo aparte: la pantalla nunca debe esperar a la red.
// El resultado llega a onResultado (null si falló: sin internet, tiempo agotado, etc.).
object ApiClima {
    private const val BASE = "https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.67"

    private fun descargar(direccion: String): String {
        val conexion = URL(direccion).openConnection()
        conexion.connectTimeout = 5000
        conexion.readTimeout = 5000
        return conexion.getInputStream().bufferedReader().use { it.readText() }
    }

    // Temperatura exterior actual en °C
    fun temperatura(onResultado: (Double?) -> Unit) {
        Thread {
            val valor = try {
                val json = JSONObject(descargar("$BASE&current=temperature_2m"))
                json.getJSONObject("current").getDouble("temperature_2m")
            } catch (e: Exception) {
                null
            }
            onResultado(valor)
        }.start()
    }

    // Probabilidad máxima de lluvia de hoy, en %
    fun probabilidadLluvia(onResultado: (Int?) -> Unit) {
        Thread {
            val valor = try {
                val json = JSONObject(descargar("$BASE&daily=precipitation_probability_max&timezone=auto"))
                json.getJSONObject("daily").getJSONArray("precipitation_probability_max").getInt(0)
            } catch (e: Exception) {
                null
            }
            onResultado(valor)
        }.start()
    }
}
