package com.example.myapplication

import android.content.Context

// ============================================================================
// PARTE 2 · Persistencia de los usuarios autorizados (SharedPreferences)
// Rúbrica: indicador 3 (los datos se conservan al cerrar la app)
// Basado en Almacen.kt de la clase 25-11.
// ============================================================================
object AlmacenUsuarios {
    private const val ARCHIVO = "acceso_bodega"
    private const val CLAVE = "usuarios"

    // Guarda la lista completa en el almacenamiento del teléfono
    fun guardar(context: Context, lista: List<UsuarioAutorizado>) {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        prefs.edit().putString(CLAVE, aTexto(lista)).apply()
    }

    // Lee la lista guardada (vacía si no hay nada)
    fun cargar(context: Context): List<UsuarioAutorizado> {
        val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        return deTexto(prefs.getString(CLAVE, "") ?: "")
    }

    // Cada usuario es una línea: id|nombre|rol|tagHash
    fun aTexto(lista: List<UsuarioAutorizado>): String =
        lista.joinToString("\n") { u ->
            "${u.id}|${limpiar(u.nombre)}|${limpiar(u.rol)}|${u.tagHash}"
        }

    fun deTexto(texto: String): List<UsuarioAutorizado> {
        if (texto.isBlank()) return emptyList()
        return texto.split("\n").mapNotNull { linea ->
            val p = linea.split("|")
            if (p.size < 4) return@mapNotNull null
            val id = p[0].toIntOrNull() ?: return@mapNotNull null
            UsuarioAutorizado(id, p[1], p[2], p[3])
        }
    }

    // El separador | y los saltos de línea no pueden ir dentro de los datos
    private fun limpiar(t: String): String = t.replace("|", "-").replace("\n", " ")
}
