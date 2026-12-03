package com.example.myapplication

// Formato de mensaje:  $TIPO,campo1,campo2*CC
// CC = XOR de todos los caracteres entre $ y *, en 2 dígitos hexadecimales
object Protocolo {

    fun checksum(cuerpo: String): String {
        var x = 0
        for (c in cuerpo) x = x xor c.code
        return "%02X".format(x)
    }

    // Arma un mensaje listo para enviar. Ejemplo: armar("CMD", "LED", "ON")
    fun armar(vararg campos: String): String {
        val cuerpo = campos.joinToString(",")
        return "\$" + cuerpo + "*" + checksum(cuerpo)
    }

    // Devuelve los campos del mensaje, o null si el mensaje es inválido o está corrupto
    fun leer(mensaje: String): List<String>? {
        val m = mensaje.trim()
        val fin = m.indexOf('*')
        if (!m.startsWith("\$") || fin < 0) return null
        val cuerpo = m.substring(1, fin)
        val chk = m.substring(fin + 1)
        if (chk.length != 2 || chk != checksum(cuerpo)) return null
        return cuerpo.split(",")
    }
}

// ============================================================================
// PARTE 3 · Mensajes del Caso 4 (Acceso a Bodega). Rúbrica: indicador 12.
// Las pantallas usan estas funciones en vez de escribir los textos a mano.
// Checksums calculados (sirven para probar el sketch por consola serial):
//   $CMD,PUERTA,OPEN*59    $CMD,PUERTA,CLOSE*1B    $GET,TAG*28
//   $ACK,PUERTA,OPEN*5A    $ACK,PUERTA,CLOSE*18    $DAT,TAG,A1B2C3D4*03
// ============================================================================
object MensajesBodega {
    fun pedirTag(): String = Protocolo.armar("GET", "TAG")
    fun abrirPuerta(): String = Protocolo.armar("CMD", "PUERTA", "OPEN")
    fun cerrarPuerta(): String = Protocolo.armar("CMD", "PUERTA", "CLOSE")

    // Mensaje con checksum alterado a propósito, para la demo del indicador 13
    fun corrupto(): String = "\$CMD,PUERTA,OPEN*00"
}
