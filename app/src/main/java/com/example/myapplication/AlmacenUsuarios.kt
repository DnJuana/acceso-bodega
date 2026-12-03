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
    fun aTexto(lista: List<UsuarioAutorizado>): String {
        // TODO PARTE 2: convertir la lista a texto (ver Almacen.kt de la clase)
        return ""
    }

    fun deTexto(texto: String): List<UsuarioAutorizado> {
        // TODO PARTE 2: convertir el texto guardado de vuelta a la lista.
        //  Cuidar líneas mal formadas para que la app no se caiga.
        return emptyList()
    }

    // El separador | y los saltos de línea no pueden ir dentro de los datos
    private fun limpiar(t: String): String = t.replace("|", "-").replace("\n", " ")
}
