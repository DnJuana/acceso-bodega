package com.example.myapplication

// ============================================================================
// PARTE 1 · Cuentas del login
// Rúbrica: indicador 8 (contraseñas comparadas con SHA-256, ninguna clave en
// texto plano en el código ni en el almacenamiento).
// ============================================================================
object Cuentas {
    private const val USUARIO_ADMIN = "admin"

    // Hash SHA-256 (64 caracteres hexadecimales); nunca escribir la clave en texto plano
    private const val HASH_ADMIN = "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4"

    fun validar(usuario: String, clave: String): Boolean {
        if (usuario.isBlank() || clave.isBlank()) return false
        return usuario == USUARIO_ADMIN && sha256(clave) == HASH_ADMIN
    }
}
