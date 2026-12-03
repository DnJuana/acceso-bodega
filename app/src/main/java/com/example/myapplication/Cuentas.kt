package com.example.myapplication

// ============================================================================
// PARTE 1 · Cuentas del login
// Rúbrica: indicador 8 (contraseñas comparadas con SHA-256, ninguna clave en
// texto plano en el código ni en el almacenamiento).
// ============================================================================
object Cuentas {
    private const val USUARIO_ADMIN = "admin"

    // TODO PARTE 1: poner aquí SOLO el hash SHA-256 de la clave, nunca la clave.
    //  Ejemplo del kit: sha256("1234") = 03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4
    private const val HASH_ADMIN = "TODO"

    fun validar(usuario: String, clave: String): Boolean {
        // TODO PARTE 1: return usuario == USUARIO_ADMIN && sha256(clave) == HASH_ADMIN
        //  (opcional: más cuentas, o guardar los hashes en SharedPreferences)
        return usuario.isNotBlank()   // TEMPORAL: deja entrar a cualquiera. QUITAR.
    }
}
