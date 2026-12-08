package com.example.myapplication

import android.content.Context

// ============================================================================
// PARTE 4 · Control de seguridad propio del Caso 4
// "Solo los TAG autorizados abren la puerta (guardados como hash) y cada
//  intento rechazado queda en la bitácora."
// Rúbrica: indicador 7 (6 pts) y parte del 13.
// ============================================================================
object ControlAcceso {

    // Normaliza con trim() y mayúsculas antes de hashear para que "tag-001" y " TAG-001 " den el mismo hash.
    fun hashTag(codigo: String): String {
        val limpio = codigo.trim().uppercase()
        return sha256(limpio)
    }

    // Busca al usuario dueño de la tarjeta leída comparando hashes. Si no coincide, devuelve null.
    fun buscarUsuario(tagLeido: String, usuarios: List<UsuarioAutorizado>): UsuarioAutorizado? {
        val limpio = tagLeido.trim()
        if (limpio.isEmpty()) return null
        val hashLeido = hashTag(limpio)
        return usuarios.firstOrNull { it.tagHash.equals(hashLeido, ignoreCase = true) }
    }

    // Registra en la bitácora un acceso permitido.
    fun registrarAcceso(context: Context, usuario: UsuarioAutorizado) {
        Bitacora.registrar(context, "ACCESO OK | ${usuario.nombre} (${usuario.rol})")
    }

    // Registra en la bitácora un intento rechazado enmascarando el TAG para no exponerlo completo.
    fun registrarRechazo(context: Context, tagLeido: String) {
        val limpio = tagLeido.trim().uppercase()
        val tagOculto = when {
            limpio.isEmpty() -> "VACIO"
            limpio.length <= 4 -> "****$limpio"
            else -> "****${limpio.takeLast(4)}"
        }
        Bitacora.registrar(context, "ACCESO RECHAZADO | TAG $tagOculto")
    }
}