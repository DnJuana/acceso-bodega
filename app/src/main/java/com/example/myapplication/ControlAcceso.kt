package com.example.myapplication

import android.content.Context

// ============================================================================
// PARTE 4 · Control de seguridad propio del Caso 4
// "Solo los TAG autorizados abren la puerta (guardados como hash) y cada
//  intento rechazado queda en la bitácora."
// Rúbrica: indicador 7 (6 pts) y parte del 13.
// ============================================================================
object ControlAcceso {

    // Convierte el código de una tarjeta en el hash que se guarda.
    // Se usa al crear/editar un usuario (Parte 2) y al verificar una lectura.
    fun hashTag(codigo: String): String {
        // TODO PARTE 4: normalizar (trim + mayúsculas) y devolver sha256(...).
        //  Nunca devolver ni guardar el código en claro.
        return codigo
    }

    // Busca al usuario dueño de la tarjeta leída. null = tarjeta NO autorizada.
    fun buscarUsuario(tagLeido: String, usuarios: List<UsuarioAutorizado>): UsuarioAutorizado? {
        // TODO PARTE 4: comparar hashTag(tagLeido) con el tagHash de cada usuario.
        return null
    }

    // Registra en la bitácora un acceso permitido.
    fun registrarAcceso(context: Context, usuario: UsuarioAutorizado) {
        // TODO PARTE 4: Bitacora.registrar(context, "ACCESO OK | ${usuario.nombre} (${usuario.rol})")
    }

    // Registra en la bitácora un intento rechazado.
    fun registrarRechazo(context: Context, tagLeido: String) {
        // TODO PARTE 4: Bitacora.registrar(...). Pensar: ¿conviene guardar el TAG
        //  completo o solo una parte (ej: "****C3D4")? Es pregunta típica de defensa.
    }
}
