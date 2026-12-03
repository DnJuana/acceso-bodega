package com.example.myapplication

// ============================================================================
// PARTE 3 · Conexión y protocolo
// Rúbrica: indicador 4 (interfaz Conexion + simulador) e indicador 12 (protocolo)
// Archivo base: kit de la evaluación. Lo que está marcado con TODO es del Caso 4.
// ============================================================================

// Contrato que usan las pantallas. No saben si detrás hay un simulador o Bluetooth real.
// IMPORTANTE: las pantallas solo deben conocer "Conexion", nunca "SimuladorConexion".
interface Conexion {
    fun conectar(): Boolean
    fun enviar(mensaje: String)
    fun recibir(): String?      // null si no hay mensajes pendientes
    fun cerrar()
}

// Simula al microcontrolador de la bodega (lector de tarjetas + cerradura).
// Responde con el mismo protocolo que el sketch .ino.
class SimuladorConexion : Conexion {
    private var conectado = false
    private val cola = ArrayDeque<String>()

    // Tarjetas que el "lector" puede simular. Una autorizada y otras no.
    // TODO PARTE 3: ajustar estos códigos con el grupo (deben coincidir con los
    //  que se registren en el CRUD para la demo) y con los del sketch .ino.
    private val tarjetasDePrueba = listOf("A1B2C3D4", "CAFE1234", "DEADBEEF")

    override fun conectar(): Boolean {
        conectado = true
        return true
    }

    override fun enviar(mensaje: String) {
        if (!conectado) return
        val campos = Protocolo.leer(mensaje)
        if (campos == null) {
            cola.add(Protocolo.armar("ERR", "CHK"))
            return
        }
        when {
            // TODO PARTE 3: aceptar SOLO las órdenes de la puerta:
            //   $CMD,PUERTA,OPEN*59  -> responder $ACK,PUERTA,OPEN*5A
            //   $CMD,PUERTA,CLOSE*1B -> responder $ACK,PUERTA,CLOSE*18
            //  Cualquier otro CMD debe responder ERR,CMD.
            campos[0] == "CMD" && campos.size == 3 ->
                cola.add(Protocolo.armar("ACK", campos[1], campos[2]))

            // TODO PARTE 3: responder la lectura de tarjeta:
            //   $GET,TAG*28 -> $DAT,TAG,<codigo>*CC  (usar tarjetasDePrueba.random())
            campos[0] == "GET" && campos.size == 2 && campos[1] == "TAG" ->
                cola.add(Protocolo.armar("ERR", "CMD"))   // <- reemplazar

            else -> cola.add(Protocolo.armar("ERR", "CMD"))
        }
    }

    override fun recibir(): String? = cola.removeFirstOrNull()

    override fun cerrar() {
        conectado = false
        cola.clear()
    }

    // TODO PARTE 3 (opcional, ayuda a la demo del indicador 13):
    //  una forma de que el simulador devuelva a veces un mensaje con checksum
    //  malo, por ejemplo "$DAT,TAG,A1B2C3D4*00", para mostrar que la app lo descarta.
}

// TODO PARTE 3 (opcional): class BluetoothConexion : Conexion { ... }
//  Solo si hay hardware real. La entrega se evalúa con el simulador.
