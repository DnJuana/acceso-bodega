package com.example.myapplication

// ============================================================================
// PARTE 2 · Entidad del CRUD (Caso 4): Usuario autorizado
// OJO: el código de la tarjeta NUNCA se guarda en claro, solo su hash (Parte 4).
// ============================================================================
data class UsuarioAutorizado(
    val id: Int,
    val nombre: String,
    val rol: String,        // ej: Administrador, Bodeguero, Visita
    val tagHash: String     // sha256 del código de tarjeta (64 caracteres hex)
)
